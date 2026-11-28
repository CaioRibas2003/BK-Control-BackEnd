package io.github.CaioRibas2003.bk_control.DTO.Response;

public record ReplenishmentItemResponseDTO(
        Long id,
        Long productId,
        String productName,
        String barcode,
        boolean productActive,
        Double quantity,
        boolean replenished
) {
}
