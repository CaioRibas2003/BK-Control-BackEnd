package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDTO(
        @NotBlank(message = "Nova senha e obrigatoria.")
        @Size(min = 8, message = "Nova senha deve ter no minimo 8 caracteres.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
                message = "Nova senha deve ter no minimo 8 caracteres, com letras e numeros."
        )
        String newPassword
) {
}
