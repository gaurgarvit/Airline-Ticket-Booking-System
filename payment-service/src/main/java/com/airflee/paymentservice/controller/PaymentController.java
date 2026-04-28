package com.airflee.paymentservice.controller;

import com.airflee.paymentservice.dto.PaymentInitResponse;
import com.airflee.paymentservice.dto.PaymentRequest;
import com.airflee.paymentservice.dto.PaymentResponse;
import com.airflee.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    /**
     * Initiate a new payment — creates a Stripe PaymentIntent and returns the clientSecret.
     */
    @PostMapping
    public ResponseEntity<PaymentInitResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPayment(request));
    }

    /**
     * Get payment by internal payment ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getPaymentById(id));
    }

    /**
     * Get payment by booking ID.
     */
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentResponse> getByBookingId(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getPaymentByBookingId(bookingId));
    }

    /**
     * Get all payments (admin use).
     */
    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAll() {
        return ResponseEntity.ok(service.getAllPayments());
    }
}
