package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "Email e obrigatorio.")
        @Email(message = "Email invalido.")
        String email,

        @NotBlank(message = "Senha e obrigatoria.")
        String password
) {
}
