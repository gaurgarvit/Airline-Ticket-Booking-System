package com.airflee.notificationservice.service;

import com.airflee.notificationservice.dto.NotificationRequest;
import com.airflee.notificationservice.entity.Notification;
import com.airflee.notificationservice.entity.NotificationStatus;
import com.airflee.notificationservice.entity.NotificationType;
import com.airflee.notificationservice.exception.NotificationException;
import com.airflee.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final NotificationRepository repository;

    @Override
    public void sendEmail(NotificationRequest request) {

        try {
            SimpleMailMessage mail = new SimpleMailMessage();

            mail.setTo(request.getEmail());
            mail.setSubject("Booking Confirmation");
            mail.setText(request.getMessage());

            mailSender.send(mail);

            repository.save(Notification.builder()
                    .userId(request.getUserId())
                    .email(request.getEmail())
                    .message(request.getMessage())
                    .type(NotificationType.EMAIL)
                    .status(NotificationStatus.SENT)
                    .build());

        } catch (Exception e) {

            repository.save(Notification.builder()
                    .userId(request.getUserId())
                    .email(request.getEmail())
                    .message(request.getMessage())
                    .type(NotificationType.EMAIL)
                    .status(NotificationStatus.FAILED)
                    .build());

            throw new NotificationException("Email sending failed");
        }
    }
}
