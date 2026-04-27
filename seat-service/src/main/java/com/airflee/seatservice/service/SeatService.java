package com.airflee.seatservice.service;

import com.airflee.seatservice.entity.Seat;
import com.airflee.seatservice.entity.SeatClass;

import java.util.List;

public interface SeatService {
    List<Seat> getSeatMap(Long flightId);
    Seat holdSeat(Long flightId, String seatNumber);
    Seat confirmSeat(Long flightId, String seatNumber);
    void releaseSeat(Long flightId, String seatNumber);
    void createSeatsForFlight(Long flightId, int totalSeats);
    List<Seat> getAvailableSeats(Long flightId);
    List<Seat> getSeatsByClass(Long flightId, SeatClass seatClass);
    Seat getSeat(Long flightId, String seatNumber);
}
