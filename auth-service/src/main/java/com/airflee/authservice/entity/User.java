package com.airflee.authservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    private String name;

    @Column(unique = true)
    private String email;

    private String password;
    private String phone;

    private String role;   // passenger /admin /staff

    private String provider;
    private boolean isActive = true;
    private String passportNumber;
    private String nationality;
    private LocalDateTime createdAt;
}
