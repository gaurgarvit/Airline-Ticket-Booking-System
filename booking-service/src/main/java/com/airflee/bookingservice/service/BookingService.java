package com.airflee.bookingservice.service;

import com.airflee.bookingservice.entity.Booking;

import java.util.List;

public interface BookingService {

    Booking createBooking(Long userId, Long flightId,
                          String seatNumber, Long passengerId);

    Booking confirmBooking(Long bookingId);

    void cancelBooking(Long bookingId);

    List<Booking> getBookings(Long userId);
}
