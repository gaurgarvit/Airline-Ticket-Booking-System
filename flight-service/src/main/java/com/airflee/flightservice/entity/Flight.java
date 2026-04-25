package com.airflee.flightservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Flight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long flightId;

    @NotBlank(message = "Flight number cannot be blank")
    private String flightNumber;

    @NotBlank(message = "Airline ID cannot be blank")
    private String airlineId;

    @NotBlank(message = "Origin cannot be blank")
    private String origin;

    @NotBlank(message = "Destination cannot be blank")
    private String destination;

    @NotNull(message = "Departure time is required")
    @FutureOrPresent(message = "Departure time cannot be in the past")
    private LocalDateTime departureTime;

    @NotNull(message = "Arrival time is required")
    @FutureOrPresent(message = "Arrival time cannot be in the past")
    private LocalDateTime arrivalTime;

    @Min(value = 1, message = "Duration must be at least 1 minute")
    private int durationMinutes;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Status is required")
    private FlightStatus status; // ON_TIME / DELAYED / CANCELLED

    @NotBlank(message = "Aircraft type cannot be blank")
    private String aircraftType;

    @Min(value = 1, message = "Total seats must be at least 1")
    private int totalSeats;

    @Min(value = 0, message = "Available seats cannot be negative")
    private int availableSeats;

    @Positive(message = "Base price must be positive")
    private double basePrice;
}
