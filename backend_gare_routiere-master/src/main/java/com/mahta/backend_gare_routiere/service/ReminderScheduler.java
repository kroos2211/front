package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.entity.Booking;
import com.mahta.backend_gare_routiere.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderScheduler {

    private final BookingRepository bookingRepository;
    private final NotificationService notificationService;

    /**
     * 🔁 Exécuté chaque minute
     */
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void run() {

        LocalDateTime now = LocalDateTime.now();



        // 🔥 On récupère tous les voyages dans les 24h
        LocalDateTime end = now.plusHours(24);

        List<Booking> bookings =
                bookingRepository.findUpcomingBookings(now, end);



        for (Booking b : bookings) {

            LocalDateTime departure = b.getTrip().getDepartureTime();

            long minutes = Duration.between(now, departure).toMinutes();

            System.out.println("🧪 Booking " + b.getId() + " → " + minutes + " min");

            // ⛔ ignorer les voyages passés
            if (minutes < 0) continue;

            handle30min(b, minutes);
            handle2h(b, minutes);
            handle24h(b, minutes);
        }
    }

    // ===============================
    // 🚨 RAPPEL 30 MIN (ENVOI UNIQUE)
    // ===============================
    private void handle30min(Booking b, long minutes) {

        // 🎯 fenêtre stricte autour de 30 min
        if (minutes >= 29 && minutes <= 30) {

            if (Boolean.TRUE.equals(b.getReminder30minSent())) {
                System.out.println("⏭️ 30min déjà envoyé → " + b.getId());
                return;
            }

            notificationService.send(
                    b,
                    "🚨 Rappel 30 min : Préparez votre QR code."
            );

            b.setReminder30minSent(true);

            System.out.println("✅ 30min envoyé → " + b.getId());
        }
    }

    // ===============================
    // ⏰ RAPPEL 2H
    // ===============================
    private void handle2h(Booking b, long minutes) {

        if (minutes >= 119 && minutes <= 120) {

            if (Boolean.TRUE.equals(b.getReminder2hSent())) {
                System.out.println("⏭️ 2h déjà envoyé → " + b.getId());
                return;
            }

            notificationService.send(
                    b,
                    "⏰ Rappel 2h : Votre départ approche."
            );

            b.setReminder2hSent(true);

            System.out.println("✅ 2h envoyé → " + b.getId());
        }
    }

    // ===============================
    // 📅 RAPPEL 24H
    // ===============================
    private void handle24h(Booking b, long minutes) {

        if (minutes >= 1439 && minutes <= 1440) {

            if (Boolean.TRUE.equals(b.getReminder24hSent())) {
                System.out.println("⏭️ 24h déjà envoyé → " + b.getId());
                return;
            }

            notificationService.send(
                    b,
                    "📅 Rappel 24h : "
                            + b.getTrip().getDepartureCity()
                            + " → "
                            + b.getTrip().getArrivalCity()
            );

            b.setReminder24hSent(true);

            System.out.println("✅ 24h envoyé → " + b.getId());
        }
    }
}