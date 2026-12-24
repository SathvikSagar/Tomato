package com.tomato.tomato_live.order.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

import com.tomato.tomato_live.order.dto.CreateOrderRequest;
import com.tomato.tomato_live.order.dto.OrderItemRequest;

@Component
public class OrderRequestHasher {

    public String hash(CreateOrderRequest request) {

        StringBuilder data = new StringBuilder();

        data.append(request.restaurantId()).append("|");
        data.append(request.deliveryAddress()).append("|");
        data.append(request.deliveryLatitude()).append("|");
        data.append(request.deliveryLongitude()).append("|");

        request.items().stream()
                .sorted((a, b) -> a.menuItemId().compareTo(b.menuItemId()))
                .forEach(item -> appendItem(data, item));

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.toString().getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    private void appendItem(StringBuilder data, OrderItemRequest item) {
        data.append(item.menuItemId())
                .append(":")
                .append(item.quantity())
                .append("|");
    }
}