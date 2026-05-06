package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.entity.Booking;
import com.mahta.backend_gare_routiere.enums.BookingStatus;
import com.mahta.backend_gare_routiere.repository.BookingRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final BookingRepository bookingRepository;

    public String verifyTicket(String qrContent) {

        if (!qrContent.startsWith("BOOKING_ID:")) {
            return "INVALID QR FORMAT";
        }

        Long bookingId = Long.parseLong(
                qrContent.replace("BOOKING_ID:", "")
        );

        Booking booking = bookingRepository.findById(bookingId)
                .orElse(null);

        if (booking == null) {
            return "BOOKING NOT FOUND";
        }

        // 🔴 déjà utilisé
        if (booking.isUsed()) {
            return "ALREADY USED ❌";
        }

        // 🔴 non payé
        if (booking.getStatus() != BookingStatus.PAID) {
            return "NOT PAID";
        }

        // ✅ marquer comme utilisé
        booking.setUsed(true);
        bookingRepository.save(booking);

        return "VALID TICKET ✅";
    }
}