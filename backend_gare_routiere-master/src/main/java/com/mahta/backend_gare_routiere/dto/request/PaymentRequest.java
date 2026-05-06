package com.mahta.backend_gare_routiere.dto.request;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long bookingId;
    private String method; // CARD ou BANK_TRANSFER
}