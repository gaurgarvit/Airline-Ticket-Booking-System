package com.airflee.seatservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long seatId;

    private Long flightId;

    private String seatNumber; // 12A

    @Enumerated(EnumType.STRING)
    private SeatClass seatClass; // ECONOMY / BUSINESS / FIRST_CLASS

    @Column(name = "row_num")
    private int rowNumber;

    private String columnLetter;

    private boolean isWindow;

    private boolean isAisle;

    private boolean extraLegroom;

    @Enumerated(EnumType.STRING)
    private SeatStatus status;  // AVAILABLE, HELD, CONFIRMED

    private double priceMultiplier;
}
