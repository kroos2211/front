package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.dto.request.TripSearchRequest;
import com.mahta.backend_gare_routiere.dto.response.TripResponse; // ✅ AJOUT
import com.mahta.backend_gare_routiere.dto.response.TripTrackingResponse;
import com.mahta.backend_gare_routiere.entity.Stop;
import com.mahta.backend_gare_routiere.entity.Trip;
import com.mahta.backend_gare_routiere.repository.StopRepository;
import com.mahta.backend_gare_routiere.repository.TripRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import java.util.Comparator;
import java.time.Duration;

import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class TripService {

    private final StopRepository stopRepository;

    public TripTrackingResponse trackTrip(Long tripId) {

        List<Stop> stops = stopRepository.findByTripIdOrderByOrderIndex(tripId);

        int total = stops.size();
        int passed = 0;

        Stop current = null;
        Stop next = null;

        for (Stop s : stops) {

            if (s.getActualTime() != null) {
                passed++;
                current = s;
            } else {
                next = s;
                break;
            }
        }

        int progress = (int) ((double) passed / total * 100);

        int delay = 0;

        if (current != null) {
            delay = (int) Duration.between(
                    current.getScheduledTime(),
                    current.getActualTime()
            ).toMinutes();
        }

        String status;

        if (delay <= 0) status = "ON_TIME";
        else if (delay < 30) status = "DELAYED";
        else status = "INCIDENT";

        return new TripTrackingResponse(
                progress,
                current != null ? current.getCity() : null,
                next != null ? next.getCity() : null,
                delay,
                status
        );
    }





    private List<TripResponse> findConnections(String departure, String arrival, LocalDateTime startTime) {

        List<Trip> firstLegs = tripRepository.findByDepartureCityAndDepartureTimeAfter(departure, startTime);

        List<TripResponse> results = new ArrayList<>();

        for (Trip t1 : firstLegs) {

            List<Trip> secondLegs = tripRepository
                    .findByDepartureCityAndArrivalCityAndDepartureTimeBetween(
                            t1.getArrivalCity(),
                            arrival,
                            t1.getArrivalTime().plusMinutes(30), // minimum pause
                            t1.getArrivalTime().plusHours(6)     // max attente
                    );

            for (Trip t2 : secondLegs) {

                results.add(TripResponse.builder()
                        .departureCity(departure)
                        .arrivalCity(arrival)
                        .departureTime(t1.getDepartureTime())
                        .arrivalTime(t2.getArrivalTime())
                        .price(t1.getPrice() + t2.getPrice())
                        .availableSeats(Math.min(t1.getAvailableSeats(), t2.getAvailableSeats()))
                        .isFull(t1.getAvailableSeats() == 0 || t2.getAvailableSeats() == 0)

                        // 🔥 AJOUT ICI
                        .connections(List.of(

                                TripResponse.builder()
                                        .departureCity(t1.getDepartureCity())
                                        .arrivalCity(t1.getArrivalCity())
                                        .departureTime(t1.getDepartureTime())
                                        .arrivalTime(t1.getArrivalTime())
                                        .price(t1.getPrice())
                                        .availableSeats(t1.getAvailableSeats())
                                        .isFull(t1.getAvailableSeats() == 0)
                                        .build(),

                                TripResponse.builder()
                                        .departureCity(t2.getDepartureCity())
                                        .arrivalCity(t2.getArrivalCity())
                                        .departureTime(t2.getDepartureTime())
                                        .arrivalTime(t2.getArrivalTime())
                                        .price(t2.getPrice())
                                        .availableSeats(t2.getAvailableSeats())
                                        .isFull(t2.getAvailableSeats() == 0)
                                        .build()
                        ))

                        .build());
            }
        }

        return results;
    }

    private final TripRepository tripRepository;

    private Trip findNextAvailableTrip(Trip t) {
        return tripRepository
                .findFirstByDepartureCityAndArrivalCityAndDepartureTimeAfterAndAvailableSeatsGreaterThan(
                        t.getDepartureCity(),
                        t.getArrivalCity(),
                        t.getDepartureTime(),
                        0
                )
                .orElse(null);
    }

    public List<TripResponse> searchTrips(TripSearchRequest req) {

        // ✅ validation claire (au lieu de crash)
        if (req.getDate() == null) {
            throw new IllegalArgumentException("Date is required");
        }

        LocalDateTime start = req.getDate().atStartOfDay();
        LocalDateTime end = req.getDate().atTime(23, 59, 59);

        List<Trip> trips = tripRepository
                .findByDepartureCityAndArrivalCityAndDepartureTimeBetween(
                        req.getDepartureCity(),
                        req.getArrivalCity(),
                        start,
                        end
                );
        if (req.getSortBy() != null) {

            switch (req.getSortBy()) {

                case "price" -> trips.sort(Comparator.comparing(Trip::getPrice));

                case "departureTime" -> trips.sort(Comparator.comparing(Trip::getDepartureTime));

                case "duration" -> trips.sort(
                        Comparator.comparing(t ->
                                Duration.between(t.getDepartureTime(), t.getArrivalTime())
                        )
                );
            }
        }
        if (trips.isEmpty()) {
            return findConnections(
                    req.getDepartureCity(),
                    req.getArrivalCity(),
                    start
            );
        }

        return trips.stream().map(t -> {

            Trip nextTrip = null;

            if (t.getAvailableSeats() == 0) {
                nextTrip = findNextAvailableTrip(t);
            }

            return TripResponse.builder()
                    .id(t.getId())
                    .departureCity(t.getDepartureCity())
                    .arrivalCity(t.getArrivalCity())
                    .departureTime(t.getDepartureTime())
                    .arrivalTime(t.getArrivalTime())
                    .price(t.getPrice())
                    .availableSeats(t.getAvailableSeats())
                    .isFull(t.getAvailableSeats() == 0)

                    .nextAvailableTrip(
                            nextTrip == null ? null : TripResponse.builder()
                                    .id(nextTrip.getId())
                                    .departureCity(nextTrip.getDepartureCity())
                                    .arrivalCity(nextTrip.getArrivalCity())
                                    .departureTime(nextTrip.getDepartureTime())
                                    .arrivalTime(nextTrip.getArrivalTime())
                                    .price(nextTrip.getPrice())
                                    .availableSeats(nextTrip.getAvailableSeats())
                                    .isFull(false)
                                    .build()
                    )

                    .build();

        }).toList();
    }


}