package com.airflee.bookingservice.client;

import com.airflee.bookingservice.dto.Passenger;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name= "passenger-service")
public interface PassengerClient {

    @GetMapping("/passengers/{id}")
    Passenger getPassenger(@PathVariable Long id);
}
