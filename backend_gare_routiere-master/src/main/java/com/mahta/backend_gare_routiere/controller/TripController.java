package com.mahta.backend_gare_routiere.controller;

import com.mahta.backend_gare_routiere.dto.request.TripSearchRequest;
import com.mahta.backend_gare_routiere.dto.response.TripResponse; // ✅ AJOUT
import com.mahta.backend_gare_routiere.dto.response.TripTrackingResponse;
import com.mahta.backend_gare_routiere.service.TripService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @PostMapping("/search")
    public List<TripResponse> searchTrips(@RequestBody TripSearchRequest request) {
        return tripService.searchTrips(request);
    }
    @GetMapping("/{id}/tracking")
    public TripTrackingResponse track(@PathVariable Long id) {
        return tripService.trackTrip(id);}
}
