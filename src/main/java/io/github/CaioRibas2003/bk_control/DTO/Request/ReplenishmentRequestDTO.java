package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

public record ReplenishmentRequestDTO(
        @PositiveOrZero Long version,
        String observation,
        @NotEmpty List<@NotNull @Valid ReplenishmentItemRequestDTO> items
) {
}
