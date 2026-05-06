package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.entity.Booking;
import com.mahta.backend_gare_routiere.entity.Payment;
import com.mahta.backend_gare_routiere.enums.BookingStatus;
import com.mahta.backend_gare_routiere.enums.PaymentMethod;
import com.mahta.backend_gare_routiere.enums.PaymentStatus;
import com.mahta.backend_gare_routiere.repository.BookingRepository;
import com.mahta.backend_gare_routiere.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final PdfService pdfService;
    private final EmailService emailService;

    public Payment processPayment(Long bookingId, String method) {

        // 🔥 1. récupérer booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"
                ));

        // 🔴 2. CHECK STATUS (IMPORTANT)
        if (booking.getStatus() == BookingStatus.PAID) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This booking is already paid"
            );
        }

        // 🔴 3. CHECK EXISTING PAYMENT (DB SAFETY)
        if (paymentRepository.existsByBooking(booking)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment already exists for this booking"
            );
        }

        // 🔥 4. créer paiement
        Payment payment = Payment.builder()
                .amount(booking.getTotalPrice())
                .method(PaymentMethod.valueOf(method))
                .status(PaymentStatus.SUCCESS)
                .booking(booking)
                .build();

        // 🔥 5. update booking
        booking.setStatus(BookingStatus.PAID);

        paymentRepository.save(payment);
        bookingRepository.save(booking);

        // 🔥 6. PDF + EMAIL
        byte[] pdf = pdfService.generateTicket(booking);
        System.out.println("BOOKING USER EMAIL = " + booking.getUser().getEmail());
        emailService.sendEmailWithAttachment(
                booking.getUser().getEmail(),
                "🎫 Votre ticket",
                "Merci pour votre achat. Votre ticket est en pièce jointe.",
                pdf
        );

        return payment;
    }
}