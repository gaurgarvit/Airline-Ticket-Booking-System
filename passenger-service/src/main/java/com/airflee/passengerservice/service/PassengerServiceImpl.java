package com.airflee.passengerservice.service;

import com.airflee.passengerservice.entity.Passenger;
import com.airflee.passengerservice.exception.BadRequestException;
import com.airflee.passengerservice.exception.ResourceNotFoundException;
import com.airflee.passengerservice.repository.PassengerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import jakarta.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PassengerServiceImpl implements PassengerService {

    private final PassengerRepository repository;

    @Override
    public Passenger createPassenger(Passenger passenger) {

        if (passenger.getFullName() == null) {
            throw new BadRequestException("Name is required");
        }

        return repository.save(passenger);
    }

    @Override
    public Passenger updatePassenger(Long id, Passenger updated, Long userId) {

        Passenger passenger = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found"));

        if (!passenger.getUserId().equals(userId)) {
            throw new BadRequestException("Unauthorized access");
        }

        passenger.setFullName(updated.getFullName());
        passenger.setAge(updated.getAge());
        passenger.setGender(updated.getGender());
        passenger.setPassportNumber(updated.getPassportNumber());
        passenger.setNationality(updated.getNationality());

        return repository.save(passenger);
    }

    @Override
    public Passenger getPassenger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found"));
    }

    @Override
    public List<Passenger> getPassengersByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    @Override
    public void deletePassenger(Long id, Long userId) {

        Passenger passenger = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Passenger not found"));

        if (!passenger.getUserId().equals(userId)) {
            throw new BadRequestException("Unauthorized");
        }

        repository.delete(passenger);
    }
}