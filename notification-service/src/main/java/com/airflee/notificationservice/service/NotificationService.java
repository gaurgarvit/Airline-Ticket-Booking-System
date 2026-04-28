package com.airflee.notificationservice.service;

import com.airflee.notificationservice.dto.NotificationRequest;

public interface NotificationService {

    void sendEmail(NotificationRequest request);
}
