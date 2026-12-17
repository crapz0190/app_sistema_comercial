package com.appcomercial.comercial.dtos.clienteDtos;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ClienteRequestDTO(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números")
        String dni,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 4, max = 20, message = "El nombre debe tener entre 4 y 20 caracteres")
        @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El nombre solo puede contener letras y espacios")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(min = 4, max = 20, message = "El apellido debe tener entre 4 y 20 caracteres")
        // ACÁ ESTABA EL ERROR: Le aplicamos la misma regla que al nombre
        @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$", message = "El apellido solo puede contener letras y espacios")
        String apellido,

        @NotBlank(message = "El email es obligatorio")
        @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,4}$",
                message = "El formato del email es inválido")
        @Size(max = 100, message = "El email no puede exceder los 100 caracteres")
        String email,

        @NotNull(message = "El límite de crédito es obligatorio")
        @PositiveOrZero(message = "El límite de crédito no puede ser negativo")
        @DecimalMax(value = "700000.00", message = "El límite de crédito no puede superar los 700.000,00")
        BigDecimal limiteCredito,

        boolean fiadoHabilitado
) {
}
