package com.airflee.seatservice.service;

import com.airflee.seatservice.entity.Seat;
import com.airflee.seatservice.entity.SeatClass;
import com.airflee.seatservice.entity.SeatStatus;
import com.airflee.seatservice.exceptions.ResourceNotFoundException;
import com.airflee.seatservice.exceptions.SeatAlreadyBookedException;
import com.airflee.seatservice.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SeatServiceImpl implements SeatService{
    private final SeatRepository seatRepository;

    @Override
    public List<Seat> getSeatMap(Long flightId) {
        return seatRepository.findByFlightId(flightId);
    }

    @Override
    public Seat holdSeat(Long flightId, String seatNumber) {
        Seat seat = seatRepository.findByFlightIdAndSeatNumber(flightId, seatNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if (seat.getStatus() != SeatStatus.AVAILABLE) {
            throw new SeatAlreadyBookedException("Seat already booked or held");
        }

        seat.setStatus(SeatStatus.HELD);
        return seatRepository.save(seat);
    }

    @Override
    public Seat confirmSeat(Long flightId, String seatNumber) {
        Seat seat = seatRepository.findByFlightIdAndSeatNumber(flightId, seatNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if (seat.getStatus() != SeatStatus.HELD) {
            throw new SeatAlreadyBookedException("Seat not in HELD state");
        }

        seat.setStatus(SeatStatus.CONFIRMED);
        return seatRepository.save(seat);
    }

    @Override
    public void releaseSeat(Long flightId, String seatNumber) {
        Seat seat = seatRepository.findByFlightIdAndSeatNumber(flightId, seatNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        seat.setStatus(SeatStatus.AVAILABLE);
        seatRepository.save(seat);
    }

    @Override
    public void createSeatsForFlight(Long flightId, int totalSeats) {

        List<Seat> seats = new ArrayList<>();

        int rows = totalSeats / 6; // assuming 6 seats per row
        char[] columns = {'A', 'B', 'C', 'D', 'E', 'F'};

        for (int i = 1; i <= rows; i++) {
            for (char col : columns) {

                String seatNumber = i + String.valueOf(col);

                Seat seat = Seat.builder()
                        .flightId(flightId)
                        .seatNumber(seatNumber)
                        .seatClass(i <= 5 ? SeatClass.BUSINESS : SeatClass.ECONOMY)
                        .rowNumber(i)
                        .columnLetter(String.valueOf(col))
                        .isWindow(col == 'A' || col == 'F')
                        .isAisle(col == 'C' || col == 'D')
                        .extraLegroom(i <= 2)
                        .status(SeatStatus.AVAILABLE)
                        .priceMultiplier(i <= 5 ? 2.0 : 1.0)
                        .build();

                seats.add(seat);
            }
        }

        seatRepository.saveAll(seats);
    }

    @Override
    public List<Seat> getAvailableSeats(Long flightId) {
        return seatRepository.findByFlightIdAndStatus(flightId, SeatStatus.AVAILABLE);
    }

    @Override
    public List<Seat> getSeatsByClass(Long flightId, SeatClass seatClass) {
        return seatRepository.findByFlightIdAndSeatClass(flightId, seatClass);
    }


    @Override
    public Seat getSeat(Long flightId, String seatNumber) {

        return seatRepository.findByFlightIdAndSeatNumber(flightId, seatNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));
    }
}
