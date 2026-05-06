package com.mahta.backend_gare_routiere.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class QrSecurityService {

    @Value("${app.qr.secret:MY_SECRET_KEY_123}")
    private String secret;

    public String generateSignature(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
            mac.init(key);

            byte[] bytes = mac.doFinal(data.getBytes());

            return Base64.getEncoder().encodeToString(bytes);

        } catch (Exception e) {
            throw new RuntimeException("Error generating QR signature", e);
        }
    }

    public boolean isValid(String data, String signature) {
        String expected = generateSignature(data);

        // 🔐 comparaison sécurisée
        return java.security.MessageDigest.isEqual(
                expected.getBytes(),
                signature.getBytes()
        );
    }
}