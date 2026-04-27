package com.airflee.bookingservice.service;

import com.airflee.bookingservice.client.FlightClient;
import com.airflee.bookingservice.client.PassengerClient;
import com.airflee.bookingservice.client.SeatClient;
import com.airflee.bookingservice.dto.Flight;
import com.airflee.bookingservice.entity.Booking;
import com.airflee.bookingservice.entity.BookingStatus;
import com.airflee.bookingservice.exception.BookingException;
import com.airflee.bookingservice.exception.ResourceNotFoundException;
import com.airflee.bookingservice.repository.BookingRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repository;
    private final SeatClient seatClient;
    private final FlightClient flightClient;
    private final PassengerClient passengerClient;

    @Override
    @Transactional
    public Booking createBooking(Long userId, Long flightId,
                                 String seatNumber, Long passengerId) {

        try {
            // validate flight
            Flight flight = flightClient.getFlight(flightId);

            // validate passenger
            passengerClient.getPassenger(passengerId);

            // hold seat (external call)
            seatClient.holdSeat(flightId, seatNumber);

            // save booking
            Booking booking = Booking.builder()
                    .userId(userId)
                    .flightId(flightId)
                    .seatNumber(seatNumber)
                    .passengerId(passengerId)
                    .status(BookingStatus.CREATED)
                    .totalPrice(flight.getBasePrice())
                    .build();

            return repository.save(booking);

        } catch (Exception ex) {

            // Compensation
            try {
                seatClient.releaseSeat(flightId, seatNumber);
            } catch (Exception ignore) {}

            throw new BookingException("Failed to create booking: " + ex.getMessage());
        }
    }

    @Override
    @Transactional
    public Booking confirmBooking(Long bookingId) {

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        try {
            seatClient.confirmSeat(booking.getFlightId(), booking.getSeatNumber());

            booking.setStatus(BookingStatus.CONFIRMED);

            return repository.save(booking);

        } catch (Exception ex) {
            throw new BookingException("Failed to confirm booking");
        }
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId) {

        Booking booking = repository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));

        try {
            seatClient.releaseSeat(booking.getFlightId(), booking.getSeatNumber());

            booking.setStatus(BookingStatus.CANCELLED);

            repository.save(booking);

        } catch (Exception ex) {
            throw new BookingException("Failed to cancel booking");
        }
    }

    @Override
    public List<Booking> getBookings(Long userId) {
        return repository.findByUserId(userId);
    }
}

