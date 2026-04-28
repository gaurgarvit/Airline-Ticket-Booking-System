package com.airflee.paymentservice.service;

import com.airflee.paymentservice.client.BookingClient;
import com.airflee.paymentservice.client.NotificationClient;
import com.airflee.paymentservice.dto.NotificationRequest;
import com.airflee.paymentservice.dto.PaymentInitResponse;
import com.airflee.paymentservice.dto.PaymentRequest;
import com.airflee.paymentservice.dto.PaymentResponse;
import com.airflee.paymentservice.entity.Payment;
import com.airflee.paymentservice.entity.PaymentStatus;
import com.airflee.paymentservice.exception.PaymentException;
import com.airflee.paymentservice.exception.ResourceNotFoundException;
import com.airflee.paymentservice.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;
    private final BookingClient bookingClient;
    private final NotificationClient notificationClient;

    @Value("${stripe.secret.key}")
    private String secretKey;

    @PostConstruct
    public void initStripe() {
        Stripe.apiKey = secretKey;
        log.info("Stripe API initialized");
    }


    @Override
    @Transactional
    public PaymentInitResponse createPayment(PaymentRequest request) {
        log.info("Creating payment for bookingId={}, amount={} {}", request.getBookingId(), request.getAmount(), request.getCurrency());

        try {
            Map<String, Object> params = new HashMap<>();
            params.put("amount", (long) (request.getAmount() * 100));  // Stripe uses smallest currency unit
            params.put("currency", request.getCurrency().toLowerCase());
            params.put("payment_method_types", List.of("card"));

            PaymentIntent intent = PaymentIntent.create(params);

            Payment payment = Payment.builder()
                    .bookingId(request.getBookingId())
                    .amount(request.getAmount())
                    .currency(request.getCurrency().toUpperCase())
                    .stripePaymentIntentId(intent.getId())
                    .status(PaymentStatus.PENDING)
                    .build();

            Payment saved = repository.save(payment);
            log.info("Payment created with id={}, intentId={}", saved.getPaymentId(), intent.getId());

            return PaymentInitResponse.builder()
                    .paymentId(saved.getPaymentId())
                    .clientSecret(intent.getClientSecret())
                    .stripePaymentIntentId(intent.getId())
                    .currency(saved.getCurrency())
                    .amount(saved.getAmount())
                    .build();

        } catch (Exception e) {
            log.error("Failed to create Stripe PaymentIntent: {}", e.getMessage());
            throw new PaymentException("Failed to initiate payment: " + e.getMessage());
        }
    }

    @Override
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
        return toResponse(payment);
    }

    @Override
    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        Payment payment = repository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for bookingId: " + bookingId));
        return toResponse(payment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }


    @Override
    @Transactional
    public void handlePaymentSuccess(Event event) {

        PaymentIntent intent = extractIntent(event);

        if (intent == null) {
            log.warn("Could not extract PaymentIntent from success event id={}", event.getId());
            return;
        }

        String stripeId = intent.getId();
        log.info("Handling payment_intent.succeeded for stripeId={}", stripeId);

        Payment payment = repository.findByStripePaymentIntentId(stripeId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for stripeId: " + stripeId));

        payment.setStatus(PaymentStatus.PAID);
        repository.save(payment);
        log.info("Payment {} updated to PAID", stripeId);

        // Confirm booking via feign client
        bookingClient.confirmBooking(payment.getBookingId());

        // Send notification — TODO: fetch real userId and email from user-service
        NotificationRequest request = new NotificationRequest();
        request.setUserId(null); // userId not available here; improve by calling user-service
        request.setEmail("user@example.com"); // TODO: fetch from user-service by bookingId
        request.setMessage("Your booking #" + payment.getBookingId() + " is confirmed! Payment of "
                + payment.getAmount() + " " + payment.getCurrency() + " received.");

        notificationClient.sendEmail(request);
    }

    @Override
    @Transactional
    public void handlePaymentFailure(Event event) {
        PaymentIntent intent = extractIntent(event);
        if (intent == null) {
            log.warn("Could not extract PaymentIntent from failure event id={}", event.getId());
            return;
        }

        String stripeId = intent.getId();
        log.info("Handling payment_intent.payment_failed for stripeId={}", stripeId);

        Payment payment = repository.findByStripePaymentIntentId(stripeId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for stripeId: " + stripeId));

        payment.setStatus(PaymentStatus.FAILED);
        repository.save(payment);
        log.info("Payment {} updated to FAILED", stripeId);
    }

    /**
     * Extracts a PaymentIntent from a Stripe Event.
     * Tries safe deserialization first; falls back to unsafe for newer API versions.
     */
    private PaymentIntent extractIntent(Event event) {
        return (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElseGet(() -> {
                    try {
                        return event.getDataObjectDeserializer().deserializeUnsafe();
                    } catch (Exception e) {
                        log.error("deserializeUnsafe failed for event {}: {}", event.getId(), e.getMessage());
                        return null;
                    }
                });
    }

    /**
     * Maps a Payment entity to a PaymentResponse DTO.
     */
    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .bookingId(payment.getBookingId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .stripePaymentIntentId(payment.getStripePaymentIntentId())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
