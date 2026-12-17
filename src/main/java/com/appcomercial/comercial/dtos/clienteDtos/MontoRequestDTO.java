package com.appcomercial.comercial.dtos.clienteDtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MontoRequestDTO(
        @NotNull @Positive(message = "El monto debe ser positivo")
        BigDecimal monto
) {
}
