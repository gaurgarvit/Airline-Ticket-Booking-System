package com.airflee.bookingservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name= "seat-service")
public interface SeatClient {

    @PutMapping("/seats/hold")
    void holdSeat(@RequestParam Long flightId, @RequestParam String seatNumber);

    @PutMapping("/seats/confirm")
    void confirmSeat(@RequestParam Long flightId, @RequestParam String seatNumber);

    @PutMapping("/seats/release")
    void releaseSeat(@RequestParam Long flightId, @RequestParam String seatNumber);
}
