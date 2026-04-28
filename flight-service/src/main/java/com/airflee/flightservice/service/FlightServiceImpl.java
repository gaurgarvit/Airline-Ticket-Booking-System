package com.airflee.flightservice.service;

import com.airflee.flightservice.client.SeatClient;
import com.airflee.flightservice.dto.Seat;
import com.airflee.flightservice.entity.Flight;
import com.airflee.flightservice.entity.FlightStatus;
import com.airflee.flightservice.exception.ResourceNotFoundException;
import com.airflee.flightservice.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FlightServiceImpl implements FlightService{
    private final FlightRepository flightRepository;
    private final SeatClient seatClient;

    // some changes
    @Override
    public Flight addFlight(Flight flight) {
        flight.setAvailableSeats(flight.getTotalSeats());
        Flight savedFlight = flightRepository.save(flight);
        
        try {
            seatClient.createSeats(savedFlight.getFlightId(), savedFlight.getTotalSeats());
        } catch (Exception e) {
            // If seat creation fails, we might want to log it or handle it.
            // For now, we just throw an exception to fail the flight creation.
            throw new RuntimeException("Failed to create seats for the flight: " + e.getMessage());
        }
        
        return savedFlight;
    }

    @Override
    public List<Flight> searchFlight(String origin, String destination) {
        return flightRepository.findByOriginAndDestination(origin, destination);
    }

    @Override
    public Flight getFlight(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Flight not found with id: " + id));
    }

    @Override
    public Flight updateFlight(Long id, Flight updatedFlight) {
        Flight flight= flightRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Flight not found with id: " + id));

        flight.setFlightNumber(updatedFlight.getFlightNumber());
        flight.setAirlineId(updatedFlight.getAirlineId());
        flight.setOrigin(updatedFlight.getOrigin());
        flight.setDestination(updatedFlight.getDestination());
        flight.setDepartureTime(updatedFlight.getDepartureTime());
        flight.setArrivalTime(updatedFlight.getArrivalTime());
        flight.setDurationMinutes(updatedFlight.getDurationMinutes());
        flight.setAircraftType(updatedFlight.getAircraftType());
        flight.setTotalSeats(updatedFlight.getTotalSeats());
        flight.setBasePrice(updatedFlight.getBasePrice());

        return flightRepository.save(flight);
    }

    @Override
    public Flight updateStatus(Long id, FlightStatus status) {
        Flight flight= flightRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Flight not found with id: " + id));

        flight.setStatus(status);

        return flightRepository.save(flight);
    }

    @Override
    public void deleteFlight(Long id) {
        Flight flight= flightRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Flight not found with id: " + id));

        flightRepository.delete(flight);
    }

    @Override
    public List<Flight> getFlightsByAirline(String airlineId) {
        return flightRepository.getFlightByAirlineId(airlineId);
    }

    @Override
    public Map<String, List<Flight>> searchRoundTrip(String origin, String destination, LocalDate departureDate, LocalDate returnDate) {
        LocalDateTime depStart= departureDate.atStartOfDay();
        LocalDateTime depEnd= departureDate.atTime(23,59);

        LocalDateTime retStart= returnDate.atStartOfDay();
        LocalDateTime retEnd= returnDate.atTime(23,59);

        List<Flight> outbound= flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
                origin, destination, depStart, depEnd
        );

        List<Flight> inbound= flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
                destination, origin, retStart, retEnd
        );

        Map<String, List<Flight>> result= new HashMap<>();
        result.put("outbound", outbound);
        result.put("return", inbound);

        return result;
    }

    @Override
    public List<Seat> getAvailableSeats(Long flightId) {
        return seatClient.getAvailableSeats(flightId);
    }
}
