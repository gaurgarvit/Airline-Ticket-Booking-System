package com.airflee.passengerservice.service;

import com.airflee.passengerservice.entity.Passenger;

import java.util.List;

public interface PassengerService {
    Passenger createPassenger(Passenger passenger);
    Passenger updatePassenger(Long id, Passenger passenger, Long userId);
    Passenger getPassenger(Long id);
    List<Passenger> getPassengersByUser(Long userId);
    void deletePassenger(Long id, Long userId);
}
