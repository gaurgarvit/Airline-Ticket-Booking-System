package com.airflee.bookingservice.controller;

import com.airflee.bookingservice.entity.Booking;
import com.airflee.bookingservice.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/bookings")
@RequiredArgsConstructor
@Validated
public class BookingController {

    private final BookingService service;

    @PostMapping
    public Booking create(@RequestHeader("X-User-Id") @Positive(message = "User ID must be positive") Long userId,
                          @RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                          @RequestParam @NotBlank(message = "Seat number is required") String seatNumber,
                          @RequestParam @Positive(message = "Passenger ID must be positive") Long passengerId) {

        return service.createBooking(userId, flightId, seatNumber, passengerId);
    }

    @PutMapping("/{id}/confirm")
    public Booking confirm(@PathVariable @Positive(message = "Booking ID must be positive") Long id) {
        return service.confirmBooking(id);
    }

    @DeleteMapping("/{id}")
    public String cancel(@PathVariable @Positive(message = "Booking ID must be positive") Long id) {
        service.cancelBooking(id);
        return "Booking cancelled";
    }

    @GetMapping
    public List<Booking> getBookings(@RequestHeader("X-User-Id") @Positive(message = "User ID must be positive") Long userId) {
        return service.getBookings(userId);
    }
}
