package com.airflee.seatservice.repository;

import com.airflee.seatservice.entity.Seat;
import com.airflee.seatservice.entity.SeatClass;
import com.airflee.seatservice.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByFlightId(Long flightId);
    Optional<Seat> findByFlightIdAndSeatNumber(Long flightId, String seatNumber);
    List<Seat> findByFlightIdAndStatus(Long flightId, SeatStatus status);
    List<Seat> findByFlightIdAndSeatClass(Long flightId, SeatClass seatClass);
}
