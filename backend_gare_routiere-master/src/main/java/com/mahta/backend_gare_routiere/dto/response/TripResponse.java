package com.mahta.backend_gare_routiere.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)

public class TripResponse {

    private Long id;
    private String departureCity;
    private String arrivalCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double price;
    private int availableSeats;
    private boolean isFull;
    private TripResponse nextAvailableTrip;
    private List<TripResponse> connections;
}