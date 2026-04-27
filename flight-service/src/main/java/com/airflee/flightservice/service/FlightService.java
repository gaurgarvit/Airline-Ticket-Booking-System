package com.airflee.flightservice.service;

import com.airflee.flightservice.dto.Seat;
import com.airflee.flightservice.entity.Flight;
import com.airflee.flightservice.entity.FlightStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface FlightService {
    Flight addFlight(Flight flight);
    List<Flight> searchFlight(String origin, String destination);
    Flight getFlight(Long id);
    Flight updateFlight(Long id, Flight updatedFlight);
    Flight updateStatus(Long id, FlightStatus status);
    void deleteFlight(Long id);
    List<Flight> getFlightsByAirline(String airlineId);
    Map<String, List<Flight>> searchRoundTrip(String origin, String destination, LocalDate start, LocalDate end);
    List<Seat> getAvailableSeats(Long flightId);

    // some methods are left
}
