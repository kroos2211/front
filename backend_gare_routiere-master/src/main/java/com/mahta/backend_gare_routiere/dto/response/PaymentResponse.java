package com.mahta.backend_gare_routiere.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponse {

    private Long id;
    private double amount;
    private String method;
    private String status;

    private Long bookingId;
}