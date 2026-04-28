package com.airflee.paymentservice.service;

import com.airflee.paymentservice.dto.PaymentInitResponse;
import com.airflee.paymentservice.dto.PaymentRequest;
import com.airflee.paymentservice.dto.PaymentResponse;
import com.stripe.model.Event;

import java.util.List;

public interface PaymentService {

    PaymentInitResponse createPayment(PaymentRequest request);

    PaymentResponse getPaymentById(Long paymentId);

    PaymentResponse getPaymentByBookingId(Long bookingId);

    List<PaymentResponse> getAllPayments();

    void handlePaymentSuccess(Event event);

    void handlePaymentFailure(Event event);
}
