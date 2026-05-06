package com.mahta.backend_gare_routiere.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TripSearchRequest {
    private String departureCity;
    private String arrivalCity;
    private LocalDate date;
    private String sortBy; // price, duration, departureTime
}