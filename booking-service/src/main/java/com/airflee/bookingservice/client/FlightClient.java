package com.airflee.bookingservice.client;

import com.airflee.bookingservice.dto.Flight;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name= "flight-service")
public interface FlightClient {

    @GetMapping("/flights/{id}")
    Flight getFlight(@PathVariable Long id);
}
