package io.github.CaioRibas2003.bk_control.DTO.Response;

import io.github.CaioRibas2003.bk_control.Model.UserRole;

import java.time.LocalDateTime;

public record UserResponseDTO(
        Long id,
        String name,
        String email,
        String cpf,
        UserRole role,
        boolean active,
        boolean firstAccess,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime deletedAt
) {
}
