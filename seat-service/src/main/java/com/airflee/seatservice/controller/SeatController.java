package com.airflee.seatservice.controller;

import com.airflee.seatservice.entity.Seat;
import com.airflee.seatservice.entity.SeatClass;
import com.airflee.seatservice.service.SeatService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seats")
@RequiredArgsConstructor
@Validated
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{flightId}")
    public List<Seat> getSeatMap(@PathVariable @Positive(message = "Flight ID must be positive") Long flightId) {
        return seatService.getSeatMap(flightId);
    }

    @PutMapping("/hold")
    public Seat holdSeat(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                         @RequestParam @NotBlank(message = "Seat number is required") String seatNumber) {
        return seatService.holdSeat(flightId, seatNumber);
    }

    @PutMapping("/confirm")
    public Seat confirmSeat(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                            @RequestParam @NotBlank(message = "Seat number is required") String seatNumber) {
        return seatService.confirmSeat(flightId, seatNumber);
    }

    @PutMapping("/release")
    public String releaseSeat(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                              @RequestParam @NotBlank(message = "Seat number is required") String seatNumber) {
        seatService.releaseSeat(flightId, seatNumber);
        return "Seat released";
    }

    @PostMapping("/create")
    public String createSeats(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                              @RequestParam @Min(value = 1, message = "Total seats must be at least 1") int totalSeats) {

        seatService.createSeatsForFlight(flightId, totalSeats);
        return "Seats created successfully";
    }

    @GetMapping("/available/{flightId}")
    public List<Seat> getAvailableSeats(@PathVariable @Positive(message = "Flight ID must be positive") Long flightId) {
        return seatService.getAvailableSeats(flightId);
    }

    @GetMapping("/class")
    public List<Seat> getSeatsByClass(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                                      @RequestParam @NotNull(message = "Seat class is required") SeatClass seatClass) {
        return seatService.getSeatsByClass(flightId, seatClass);
    }

    @GetMapping
    public Seat getSeat(@RequestParam @Positive(message = "Flight ID must be positive") Long flightId,
                        @RequestParam @NotBlank(message = "Seat number is required") String seatNumber) {

        return seatService.getSeat(flightId, seatNumber);
    }
}
