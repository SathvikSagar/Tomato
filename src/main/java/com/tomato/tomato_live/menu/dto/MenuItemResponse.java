package com.tomato.tomato_live.menu.dto;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        Boolean available
) {}