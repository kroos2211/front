package com.mahta.backend_gare_routiere.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class BookingResponse {

    private Long id;
    private UUID userId;
    private Long tripId;

    private String departureCity;
    private String arrivalCity;

    private double totalPrice;
    private String status;

    private Instant createdAt;
}