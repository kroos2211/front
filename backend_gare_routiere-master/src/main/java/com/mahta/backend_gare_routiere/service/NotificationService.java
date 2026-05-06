package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.entity.Booking;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    public void send(Booking booking, String message) {

        System.out.println("📧 EMAIL → " + booking.getUser().getEmail());
        System.out.println("📝 MSG → " + message);
    }
}