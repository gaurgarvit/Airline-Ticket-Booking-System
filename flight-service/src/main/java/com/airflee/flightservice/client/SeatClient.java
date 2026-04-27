package com.airflee.flightservice.client;

import com.airflee.flightservice.dto.Seat;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "seat-service")
public interface SeatClient {

    @GetMapping("seats/available/{flightId}")
    public List<Seat> getAvailableSeats(@PathVariable Long flightId);

    @org.springframework.web.bind.annotation.PostMapping("/seats/create")
    public void createSeats(@org.springframework.web.bind.annotation.RequestParam("flightId") Long flightId,
                            @org.springframework.web.bind.annotation.RequestParam("totalSeats") int totalSeats);
}
