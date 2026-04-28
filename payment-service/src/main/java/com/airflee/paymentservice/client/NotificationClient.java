package com.airflee.paymentservice.client;

import com.airflee.paymentservice.dto.NotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "notification-service")
public interface NotificationClient {

    @PostMapping("/notifications/email")
    String sendEmail(@RequestBody NotificationRequest request);
}
