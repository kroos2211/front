package com.mahta.backend_gare_routiere.controller;

import com.mahta.backend_gare_routiere.entity.Seat;
import com.mahta.backend_gare_routiere.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatRepository seatRepository;

    @GetMapping("/trip/{tripId}")
    public List<Seat> getAvailableSeats(@PathVariable Long tripId) {
        return seatRepository.findByTripIdAndAvailableTrue(tripId);
    }
}