package com.airflee.paymentservice.dto;

import lombok.Data;

@Data
public class NotificationRequest {

    private Long userId;
    private String email;
    private String message;
}
