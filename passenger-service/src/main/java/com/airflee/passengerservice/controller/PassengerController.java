package com.airflee.passengerservice.controller;

import com.airflee.passengerservice.entity.Passenger;
import com.airflee.passengerservice.service.PassengerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService service;

    @PostMapping
    public Passenger create(@Valid @RequestBody Passenger passenger,
                            @RequestHeader("X-User-Id") Long userId) {

        passenger.setUserId(userId);
        return service.createPassenger(passenger);
    }

    @PutMapping("/{id}")
    public Passenger update(@PathVariable Long id,
                            @Valid @RequestBody Passenger passenger,
                            @RequestHeader("X-User-Id") Long userId) {

        return service.updatePassenger(id, passenger, userId);
    }

    @GetMapping("/{id}")
    public Passenger get(@PathVariable Long id) {
        return service.getPassenger(id);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id,
                         @RequestHeader("X-User-Id") Long userId) {
        service.deletePassenger(id,userId);
        return "Passenger deleted";
    }

    @GetMapping("/my")
    public List<Passenger> getMyPassengers(
            @RequestHeader("X-User-Id") Long userId) {

        return service.getPassengersByUser(userId);
    }
}