
package com.tomato.tomato_live.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
    Long id,
    Long menuItemId,
    String menuItemName,
    BigDecimal price,
    Integer quantity,
    BigDecimal subtotal,
    Long restaurantId,
    String restaurantName
) {}
