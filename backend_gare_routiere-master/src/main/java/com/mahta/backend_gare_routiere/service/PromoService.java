package com.mahta.backend_gare_routiere.service;

import com.mahta.backend_gare_routiere.entity.PromoCode;
import com.mahta.backend_gare_routiere.repository.PromoCodeRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PromoService {

    private final PromoCodeRepository promoRepository;

    public double applyPromo(String code, double price) {

        if (code == null || code.isBlank()) return price;

        PromoCode promo = promoRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Invalid promo code"));

        if (!promo.isActive() || promo.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Promo expired");
        }

        return price - (price * promo.getDiscountPercentage() / 100);
    }
}