package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ReplenishmentMarkRequestDTO(
        @NotNull Boolean replenished,
        @NotNull @PositiveOrZero Long version
) {
}
