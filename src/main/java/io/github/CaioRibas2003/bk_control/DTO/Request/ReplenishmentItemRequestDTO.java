package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReplenishmentItemRequestDTO(
        @Positive Long id,
        @NotNull @Positive Long productId,
        @Positive Double quantity
) {
}
