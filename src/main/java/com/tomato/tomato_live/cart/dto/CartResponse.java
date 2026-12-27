
package com.tomato.tomato_live.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
    Long cartId,
    List<CartItemResponse> items,
    Integer totalItems,
    BigDecimal totalAmount
) {}
