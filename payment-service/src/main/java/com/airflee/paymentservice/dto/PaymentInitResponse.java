package com.airflee.paymentservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentInitResponse {

    private Long paymentId;
    private String clientSecret;
    private String stripePaymentIntentId;
    private String currency;
    private double amount;
}
