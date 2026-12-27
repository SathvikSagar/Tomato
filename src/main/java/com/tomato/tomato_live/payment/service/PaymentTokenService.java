
package com.tomato.tomato_live.payment.service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class PaymentTokenService {

    private final ObjectMapper objectMapper;
    private final String secret;

    private static final long TOKEN_VALIDITY_SECONDS = 300;

    public PaymentTokenService(
            ObjectMapper objectMapper,
            @Value("${app.payment.token-secret}") String secret) {

        this.objectMapper = objectMapper;
        this.secret = secret;

        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException(
                "Payment token secret must contain at least 32 characters");
        }
    }

    public record TokenClaims(
            Long orderId,
            Long customerId,
            String amount,
            String currency,
            String tokenId,
            long expiresAt) {
    }

    public record GeneratedToken(
            String token,
            String tokenId,
            OffsetDateTime expiresAt) {
    }

    public GeneratedToken generateToken(
            Long orderId,
            Long customerId,
            BigDecimal amount) {

        try {
            String tokenId = UUID.randomUUID().toString();

            long expiresAt = OffsetDateTime.now(ZoneOffset.UTC)
                    .plusSeconds(TOKEN_VALIDITY_SECONDS)
                    .toEpochSecond();

            TokenClaims claims = new TokenClaims(
                    orderId,
                    customerId,
                    amount.toPlainString(),
                    "INR",
                    tokenId,
                    expiresAt);

            String payload = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(objectMapper.writeValueAsBytes(claims));

            String signature = sign(payload);

            String token = payload + "." + signature;

            return new GeneratedToken(
                    token,
                    tokenId,
                    OffsetDateTime.ofInstant(
                            java.time.Instant.ofEpochSecond(expiresAt),
                            ZoneOffset.UTC));

        } catch (Exception e) {
            throw new IllegalStateException("Could not generate payment token", e);
        }
    }

    public TokenClaims verifyToken(String token) {

        try {
            if (token == null || token.isBlank()) {
                throw new IllegalArgumentException("Payment token is missing");
            }

            String[] parts = token.split("\\.", -1);

            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid payment token");
            }

            String expectedSignature = sign(parts[0]);

            byte[] received = Base64.getUrlDecoder().decode(parts[1]);
            byte[] expected = Base64.getUrlDecoder().decode(expectedSignature);

            if (!MessageDigest.isEqual(received, expected)) {
                throw new IllegalArgumentException("Invalid payment signature");
            }

            byte[] payload = Base64.getUrlDecoder().decode(parts[0]);

            TokenClaims claims =
                    objectMapper.readValue(payload, TokenClaims.class);

            long now = OffsetDateTime.now(ZoneOffset.UTC).toEpochSecond();

            if (claims.expiresAt() <= now) {
                throw new IllegalArgumentException("Payment token expired");
            }

            if (claims.orderId() == null
                    || claims.customerId() == null
                    || claims.tokenId() == null
                    || claims.amount() == null
                    || !"INR".equals(claims.currency())) {
                throw new IllegalArgumentException("Invalid payment token claims");
            }

            return claims;

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid payment token", e);
        }
    }

    private String sign(String payload) throws Exception {

        Mac mac = Mac.getInstance("HmacSHA256");

        SecretKeySpec key = new SecretKeySpec(
                secret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256");

        mac.init(key);

        byte[] signature = mac.doFinal(
                payload.getBytes(StandardCharsets.UTF_8));

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(signature);
    }
}
