package com.tomato.tomato_live.payment.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentSignatureVerifier {

    private final String webhookSecret;

    public PaymentSignatureVerifier(
            @Value("${app.payment.webhook-secret}") String webhookSecret) {
        this.webhookSecret = webhookSecret;
    }

    public boolean isValidSignature(String signatureHeader, String rawBody) {

        if (signatureHeader == null || rawBody == null) {
            return false;
        }

        try {
            String timestamp = null;
            String receivedSignature = null;

            for (String part : signatureHeader.split(",")) {
                String[] pair = part.trim().split("=", 2);

                if (pair.length != 2) {
                    return false;
                }

                if (pair[0].equals("t")) {
                    timestamp = pair[1];
                } else if (pair[0].equals("v1")) {
                    receivedSignature = pair[1];
                }
            }

            if (timestamp == null || receivedSignature == null) {
                return false;
            }

            long timestampValue = Long.parseLong(timestamp);

            // Reject signatures older than or more than 5 minutes ahead.
            long currentTime = System.currentTimeMillis() / 1000;

            if (Math.abs(currentTime - timestampValue) > 300) {
                return false;
            }

            String signedPayload = timestamp + "." + rawBody;

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    webhookSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] expectedSignature = mac.doFinal(
                    signedPayload.getBytes(StandardCharsets.UTF_8)
            );
            String expectedHex = HexFormat.of().formatHex(expectedSignature);

            System.out.println("========== WEBHOOK DEBUG ==========");
            System.out.println("Received timestamp: " + timestamp);
            System.out.println("Current timestamp: " + currentTime);
            System.out.println("Raw body: [" + rawBody + "]");
            System.out.println("Secret length: " + webhookSecret.length());
            System.out.println("Received signature: " + receivedSignature);
            System.out.println("Expected signature: " + expectedHex);
            System.out.println("===================================");

            byte[] actualSignature = HexFormat.of().parseHex(receivedSignature);

            return MessageDigest.isEqual(
                    expectedSignature,
                    actualSignature
            );

        } catch (Exception exception) {
            return false;
        }
    }
}