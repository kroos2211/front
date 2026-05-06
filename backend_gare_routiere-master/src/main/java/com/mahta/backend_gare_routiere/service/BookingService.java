package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.dto.request.BookingRequest;
import com.mahta.backend_gare_routiere.entity.*;
import com.mahta.backend_gare_routiere.enums.BookingStatus;
import com.mahta.backend_gare_routiere.enums.TariffCategory;
import com.mahta.backend_gare_routiere.enums.SeatType;
import com.mahta.backend_gare_routiere.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.PropertyValues;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TripRepository tripRepository;
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final PromoService promoService;
    private final SeatRepository seatRepository;

    public Booking createBooking(BookingRequest req, User user) {

        // ===============================
        // 🔍 1. RÉCUPÉRATION TRIP
        // ===============================
        Trip trip = tripRepository.findById(req.getTripId())
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        // ===============================
        // 🪑 2. GESTION SIÈGE
        // ===============================
        Seat seat = seatRepository
                .findByTripIdAndSeatNumber(trip.getId(), req.getSeatNumber())
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!seat.isAvailable()) {
            throw new RuntimeException("Seat already booked");
        }

        if (!seat.getType().equals(SeatType.valueOf(req.getSeatType()))) {
            throw new RuntimeException("Seat type mismatch");
        }

        // ===============================
        // 💰 3. CALCUL DU PRIX
        // ===============================
        double price = trip.getPrice();

        // 🔥 tarif dynamique
        price = applyTimeFactor(trip, price);
        price = applyDemandFactor(trip, price);

        // 🔥 catégorie tarifaire
        TariffCategory category = TariffCategory.valueOf(req.getTariffCategory());
        price = applyTariff(price, category);

        // 🔥 bagage
        if (req.isHasBagage()) {
            price += 20;
        }

        // 🔥 PMR (place prioritaire)
        // 👉 gratuit (logique réelle)
        if (req.isPrioritySeat()) {
            // pas de coût supplémentaire
        }

        // 🔥 ENFANT BAS ÂGE (réduction -30%)
        if (req.isBaby()) {
            price = price * 0.7;
        }

        // 🔥 promo
        price = promoService.applyPromo(req.getPromoCode(), price);

        // ===============================
        // 🧾 4. CRÉATION BOOKING
        // ===============================
        Booking booking = Booking.builder()
                .trip(trip)
                .user(user)
                .tariffCategory(category)
                .totalPrice(price)
                .status(BookingStatus.PENDING)
                .prioritySeat(req.isPrioritySeat()) // ✅ NEW
                .baby(req.isBaby())                 // ✅ NEW
                .build();

        bookingRepository.save(booking);

        // ===============================
        // 🎫 5. CRÉATION TICKET
        // ===============================
        Ticket ticket = Ticket.builder()
                .booking(booking)
                .seatNumber(req.getSeatNumber())
                .category(req.getTariffCategory())
                .qrCode("QR-" + booking.getId())
                .build();

        ticketRepository.save(ticket);

        // ===============================
        // 🔒 6. BLOQUER SIÈGE
        // ===============================
        seat.setAvailable(false);
        seatRepository.save(seat);

        return booking;
    }

    // ===============================
    // 🎯 TARIFS
    // ===============================
    private double applyTariff(double price, TariffCategory category) {
        return switch (category) {
            case STUDENT -> price * 0.8;
            case CHILD -> price * 0.7;
            case MILITARY -> price * 0.85;
            case SENIOR -> price * 0.75;
            default -> price;
        };
    }

    // ===============================
    // ⏱️ FACTEUR TEMPS
    // ===============================
    private double applyTimeFactor(Trip trip, double price) {
        long hoursBefore = java.time.Duration
                .between(java.time.LocalDateTime.now(), trip.getDepartureTime())
                .toHours();

        if (hoursBefore >= 24 * 7) {
            return price * 0.9;
        }

        if (hoursBefore < 24) {
            return price * 1.15;
        }

        return price;
    }


    // ===============================
    // 📊 FACTEUR DEMANDE
    // ===============================
    private double applyDemandFactor(Trip trip, double price) {

        int availableSeats = seatRepository.findByTripIdAndAvailableTrue(trip.getId()).size();
        int takenSeats = trip.getCapacity() - availableSeats;

        double rate = (double) takenSeats / trip.getCapacity();

        if (rate < 0.5) return price;
        if (rate < 0.8) return price * 1.10;

        return price * 1.25;
    }
    public double cancelBooking(Long bookingId, User user) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Already cancelled");
        }

        long hours = Duration.between(
                LocalDateTime.now(),
                booking.getTrip().getDepartureTime()
        ).toHours();

        double refund;

        if (hours >= 48) refund = booking.getTotalPrice();
        else if (hours >= 24) refund = booking.getTotalPrice() * 0.5;
        else refund = 0;

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        return refund;
    }
    public Booking modifyBooking(Long bookingId,
                                 Long newTripId,
                                 String newSeatNumber,
                                 User user) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking cancelled");
        }

        Trip newTrip = tripRepository.findById(newTripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        Ticket ticket = ticketRepository.findByBookingId(booking.getId()).orElseThrow();

        // 🔓 libérer ancien siège
        Seat oldSeat = seatRepository
                .findByTripIdAndSeatNumber(
                        booking.getTrip().getId(),
                        ticket.getSeatNumber()
                ).orElseThrow();

        oldSeat.setAvailable(true);
        seatRepository.save(oldSeat);

        // 🔒 nouveau siège
        Seat newSeat = seatRepository
                .findByTripIdAndSeatNumber(newTrip.getId(), newSeatNumber)
                .orElseThrow();

        if (!newSeat.isAvailable()) {
            throw new RuntimeException("Seat not available");
        }

        newSeat.setAvailable(false);
        seatRepository.save(newSeat);

        // 💰 frais
        if (booking.isModificationUsed()) {
            booking.setTotalPrice(booking.getTotalPrice() + 20);
        } else {
            booking.setModificationUsed(true);
        }

        booking.setTrip(newTrip);
        booking.setStatus(BookingStatus.PAID);

        ticket.setSeatNumber(newSeatNumber);
        ticketRepository.save(ticket);

        return bookingRepository.save(booking);
    }



    public List<Booking> getUserBookings(User user) {
        return bookingRepository.findByUserId(user.getId());
    }
}