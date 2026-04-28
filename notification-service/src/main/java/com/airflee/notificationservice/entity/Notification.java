package com.airflee.notificationservice.entity;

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
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String email;

    private String message;

    @Enumerated(EnumType.STRING)
    private NotificationType type; // EMAIL / SMS

    @Enumerated(EnumType.STRING)
    private NotificationStatus status; // SENT / FAILED
}
