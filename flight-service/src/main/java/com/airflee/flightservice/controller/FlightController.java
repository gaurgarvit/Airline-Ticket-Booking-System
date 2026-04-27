package com.airflee.flightservice.controller;

import com.airflee.flightservice.dto.Seat;
import com.airflee.flightservice.entity.Flight;
import com.airflee.flightservice.entity.FlightStatus;
import com.airflee.flightservice.service.FlightService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    public Flight addFlight(@RequestBody @Valid Flight flight, @RequestHeader("X-User-Role") String role) {
        if (!role.equals("ADMIN")) {
            throw new RuntimeException("Only ADMIN can add flight");
        }

        return flightService.addFlight(flight);
    }

    @GetMapping("/search")
    public List<Flight> searchFlight(@RequestParam String origin, @RequestParam String destination){
        return flightService.searchFlight(origin, destination);
    }

    @GetMapping("/{id}")
    public Flight getFlight(@PathVariable Long id){
        return flightService.getFlight(id);
    }

    @PutMapping("/{id}")
    public Flight updateFlight(@PathVariable Long id, @RequestBody @Valid Flight flight, @RequestHeader("X-User-Role") String role){
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Only ADMIN can update flight");
        }
        return flightService.updateFlight(id, flight);
    }

    @PutMapping("/{id}/status")
    public Flight updateStatus(@PathVariable Long id, @RequestParam("status") FlightStatus flightStatus, @RequestHeader("X-User-Role") String role){
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Only ADMIN can update flight status");
        }
        return flightService.updateStatus(id, flightStatus);
    }

    @DeleteMapping("/{id}")
    public String deleteFlight(@PathVariable Long id, @RequestHeader("X-User-Role") String role){
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Only ADMIN can delete flight");
        }
        flightService.deleteFlight(id);
        return "Flight deleted successfully";
    }

    @GetMapping("/airline/{airlineId}")
    public List<Flight> getFlightsByAirline(@PathVariable String airlineId){
        return flightService.getFlightsByAirline(airlineId);
    }

    @GetMapping("/roundtrip")
    public Map<String, List<Flight>> searchRoundTrip(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam String departureDate,
            @RequestParam String returnDate) {

        return flightService.searchRoundTrip(
                origin,
                destination,
                LocalDate.parse(departureDate),
                LocalDate.parse(returnDate)
        );
    }

    @GetMapping("/{flightId}/available-seats")
    public List<Seat> getAvailableSeats(@PathVariable Long flightId) {
        return flightService.getAvailableSeats(flightId);
    }
}
