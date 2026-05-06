package com.mahta.backend_gare_routiere.controller;

import com.mahta.backend_gare_routiere.dto.request.BookingRequest;
import com.mahta.backend_gare_routiere.dto.response.BookingResponse;
import com.mahta.backend_gare_routiere.entity.Booking;
import com.mahta.backend_gare_routiere.entity.User;
import com.mahta.backend_gare_routiere.repository.UserRepository;
import com.mahta.backend_gare_routiere.service.BookingService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    @PostMapping("/{id}/cancel")
    public double cancel(@PathVariable Long id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String value = authentication.getName();

        User user;

        if (value.contains("@")) {
            user = userRepository.findByEmailIgnoreCase(value)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            user = userRepository.findById(UUID.fromString(value))
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        return bookingService.cancelBooking(id, user);
    }
    @PostMapping("/{id}/modify")
    public BookingResponse modify(@PathVariable Long id,
                                  @RequestParam Long newTripId,
                                  @RequestParam String seatNumber) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String value = authentication.getName();

        User user;

        if (value.contains("@")) {
            user = userRepository.findByEmailIgnoreCase(value)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            user = userRepository.findById(UUID.fromString(value))
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        Booking booking = bookingService.modifyBooking(id, newTripId, seatNumber, user);

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(user.getId())
                .tripId(booking.getTrip().getId())
                .departureCity(booking.getTrip().getDepartureCity())
                .arrivalCity(booking.getTrip().getArrivalCity())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus().name())
                .createdAt(booking.getCreatedAt())
                .build();
    }
    @GetMapping("/my")
    public java.util.List<BookingResponse> myBookings() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String value = authentication.getName();

        User user;

        if (value.contains("@")) {
            user = userRepository.findByEmailIgnoreCase(value)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            user = userRepository.findById(UUID.fromString(value))
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        return bookingService.getUserBookings(user).stream().map(b ->
                BookingResponse.builder()
                        .id(b.getId())
                        .userId(user.getId())
                        .tripId(b.getTrip().getId())
                        .departureCity(b.getTrip().getDepartureCity())
                        .arrivalCity(b.getTrip().getArrivalCity())
                        .totalPrice(b.getTotalPrice())
                        .status(b.getStatus().name())
                        .createdAt(b.getCreatedAt())
                        .build()
        ).toList();
    }
    @PostMapping
    public BookingResponse create(@RequestBody BookingRequest req) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String value = authentication.getName();

        User user;

        if (value.contains("@")) {
            user = userRepository.findByEmailIgnoreCase(value)
                    .orElseThrow(() -> new RuntimeException("User not found"));
        } else {
            user = userRepository.findById(UUID.fromString(value))
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        Booking booking = bookingService.createBooking(req, user);

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(user.getId())
                .tripId(booking.getTrip().getId())
                .departureCity(booking.getTrip().getDepartureCity())
                .arrivalCity(booking.getTrip().getArrivalCity())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus().name())
                .createdAt(booking.getCreatedAt())
                .build();
    }

}