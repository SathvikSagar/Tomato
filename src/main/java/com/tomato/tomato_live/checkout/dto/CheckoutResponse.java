package com.tomato.tomato_live.checkout.dto;

import java.util.List;
import com.tomato.tomato_live.order.dto.CreateOrderResponse;

public record CheckoutResponse(
    List<CreateOrderResponse> orders
) {}