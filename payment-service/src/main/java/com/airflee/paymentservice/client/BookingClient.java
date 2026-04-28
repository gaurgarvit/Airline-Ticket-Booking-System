package com.airflee.paymentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "booking-service")
public interface BookingClient {

    @PutMapping("/bookings/{id}/confirm")
    void confirmBooking(@PathVariable("id") Long bookingId);
}
