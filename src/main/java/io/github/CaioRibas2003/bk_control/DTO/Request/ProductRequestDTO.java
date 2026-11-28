package io.github.CaioRibas2003.bk_control.DTO.Request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequestDTO(

        @NotBlank(message = "Nome e obrigatorio.")
        @Size(max = 150, message = "O produto deve ter no maximo 150 caracteres.")
        String name,

        @NotBlank(message = "O numero do codigo de barras e obrigatorio.")
        @Pattern(regexp = "\\d+", message = "O codigo de barras deve conter apenas numeros.")
        String barcode,

        @NotNull(message = "O preco e obrigatorio.")
        @DecimalMin(value = "0.01", message = "O preco deve ser maior que 0.")
        @DecimalMax(value = "9999.99", message = "O preco nao deve ultrapassar R$: 9999,99.")
        BigDecimal price
) {
}
