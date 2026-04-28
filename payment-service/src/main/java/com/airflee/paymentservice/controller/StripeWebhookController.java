package com.airflee.paymentservice.controller;


import com.airflee.paymentservice.service.PaymentService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.net.Webhook;
import jakarta.servlet.http.HttpServletRequest;
import com.stripe.model.Event;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class StripeWebhookController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(HttpServletRequest request,
                                @RequestHeader("Stripe-Signature") String sigHeader)
            throws IOException {

        String payload = getPayload(request);

        try {
            Event event = Webhook.constructEvent(payload, sigHeader, webhookSecret);

            // 🔥 Handle events
            switch (event.getType()) {

                case "payment_intent.succeeded":
                    paymentService.handlePaymentSuccess(event);
                    break;

                case "payment_intent.payment_failed":
                    paymentService.handlePaymentFailure(event);
                    break;

                default:
                    // Unhandled event type - acknowledge receipt
                    break;
            }

            return ResponseEntity.ok("Success");

        } catch (SignatureVerificationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid Stripe signature: " + e.getMessage());
        }
    }

    private String getPayload(HttpServletRequest request) throws IOException {
        // Read raw bytes to preserve newlines - required for Stripe signature verification
        byte[] body = request.getInputStream().readAllBytes();
        return new String(body, StandardCharsets.UTF_8);
    }
}
