package com.airflee.passengerservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Passenger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long passengerId;

    private Long userId;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @Positive(message = "Age must be a positive number")
    private int age;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Passport number is required")
    @Size(min = 5, max = 20, message = "Passport number must be between 5 and 20 characters")
    private String passportNumber;

    @NotBlank(message = "Nationality is required")
    private String nationality;
}
