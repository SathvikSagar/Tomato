
package com.tomato.tomato_live.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SupportAskRequest(
    @NotNull Long orderId,
    @NotBlank String question
) {}
