package com.airflee.bookingservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;

    private Long userId;
    private Long flightId;

    private String seatNumber;

    private Long passengerId;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // CREATED / CONFIRMED / CANCELLED

    private double totalPrice;
}