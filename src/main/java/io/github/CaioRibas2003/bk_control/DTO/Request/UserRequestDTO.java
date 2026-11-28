package io.github.CaioRibas2003.bk_control.DTO.Request;

import io.github.CaioRibas2003.bk_control.Model.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

        @NotBlank(message = "Nome e obrigatorio.")
        @Size(max = 150, message = "Nome deve ter no maximo 150 caracteres.")
        String name,

        @NotBlank(message = "Email e obrigatorio.")
        @Email(message = "Email invalido.")
        String email,

        @NotBlank(message = "CPF e obrigatorio.")
        @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 numeros.")
        String cpf,

        @NotBlank(message = "Senha e obrigatoria.")
        @Size(min = 8, message = "Senha deve ter no minimo 8 caracteres.")
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
                message = "Senha deve ter no minimo 8 caracteres, com letras e numeros."
        )
        String password,

        @NotNull(message = "Role e obrigatoria.")
        UserRole role
) {
}
