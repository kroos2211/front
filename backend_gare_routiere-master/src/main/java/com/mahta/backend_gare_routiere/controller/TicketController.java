package com.mahta.backend_gare_routiere.controller;

import com.mahta.backend_gare_routiere.entity.Booking;
import com.mahta.backend_gare_routiere.repository.BookingRepository;
import com.mahta.backend_gare_routiere.service.PdfService;
import com.mahta.backend_gare_routiere.service.QrSecurityService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final BookingRepository bookingRepository;
    private final PdfService pdfService;
    private final QrSecurityService qrSecurityService;

    // ===============================
    // 📄 Télécharger PDF
    // ===============================
    @GetMapping("/{bookingId}/pdf")
    public ResponseEntity<byte[]> downloadTicket(@PathVariable Long bookingId) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        byte[] pdf = pdfService.generateTicket(booking);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ticket.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // ===============================
    // 🔐 Vérification QR
    // ===============================
    @PostMapping("/verify")
    public String verifyTicket(@RequestBody String qrContent) {

        try {

            if (!qrContent.contains("|SIGN:")) {
                return "INVALID FORMAT ❌";
            }

            String[] parts = qrContent.split("\\|");

            if (parts.length != 2) {
                return "INVALID FORMAT ❌";
            }

            String data = parts[0]; // BOOKING_ID:2
            String signature = parts[1].replace("SIGN:", "");

            // 🔐 Vérifier signature
            if (!qrSecurityService.isValid(data, signature)) {
                return "FAKE QR ❌";
            }

            Long bookingId = Long.parseLong(data.split(":")[1]);

            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found"));

            // 🔥 Anti double scan
            if (booking.isUsed()) {
                return "ALREADY USED ❌";
            }

            // 🔥 Marquer comme utilisé
            booking.setUsed(true);
            bookingRepository.save(booking);

            return "VALID TICKET ✅";

        } catch (Exception e) {
            return "INVALID QR ❌";
        }
    }
}