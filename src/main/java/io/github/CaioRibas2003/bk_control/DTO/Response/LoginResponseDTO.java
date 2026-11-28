package io.github.CaioRibas2003.bk_control.DTO.Response;

public record LoginResponseDTO(
        String token,
        String type,
        boolean firstAccess
) {
}
