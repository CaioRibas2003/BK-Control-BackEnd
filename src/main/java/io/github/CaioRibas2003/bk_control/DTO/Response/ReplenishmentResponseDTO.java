package io.github.CaioRibas2003.bk_control.DTO.Response;

import java.time.Instant;
import java.util.List;

public record ReplenishmentResponseDTO(
        Long id,
        Long creatorId,
        String creatorName,
        Instant createdAt,
        String observation,
        Long version,
        List<ReplenishmentItemResponseDTO> items
) {
}
