package com.mahta.backend_gare_routiere.service;

import com.itextpdf.kernel.pdf.*;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import com.mahta.backend_gare_routiere.entity.Booking;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@RequiredArgsConstructor
@Service
public class PdfService {

    private final QrSecurityService qrSecurityService;

    public byte[] generateTicket(Booking booking) {

        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // =========================
            // 🎫 HEADER
            // =========================
            document.add(new Paragraph("🎫 BUS TICKET")
                    .setBold()
                    .setFontSize(20));

            document.add(new Paragraph("Client: " + booking.getUser().getEmail()));
            document.add(new Paragraph("From: " + booking.getTrip().getDepartureCity()));
            document.add(new Paragraph("To: " + booking.getTrip().getArrivalCity()));
            document.add(new Paragraph("Price: " + booking.getTotalPrice() + " DH"));

            // =========================
            // 🔥 OPTIONS (NOUVEAU)
            // =========================
            if (Boolean.TRUE.equals(booking.getPrioritySeat())) {
                document.add(new Paragraph("Option: Place prioritaire (PMR)"));
            }

            if (Boolean.TRUE.equals(booking.getBaby())) {
                document.add(new Paragraph("Option: Enfant en bas âge (-30%)"));
            }

            // =========================
            // 🔐 QR SECURISE
            // =========================
            String data = "BOOKING_ID:" + booking.getId();
            String signature = qrSecurityService.generateSignature(data);
            String qrContent = data + "|SIGN:" + signature;

            // DEBUG
            System.out.println("QR CONTENT = " + qrContent);

            BitMatrix matrix = new MultiFormatWriter()
                    .encode(qrContent, BarcodeFormat.QR_CODE, 200, 200);

            ByteArrayOutputStream qrOut = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", qrOut);

            Image qrImage = new Image(
                    com.itextpdf.io.image.ImageDataFactory.create(qrOut.toByteArray())
            );

            document.add(qrImage);

            document.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }
}