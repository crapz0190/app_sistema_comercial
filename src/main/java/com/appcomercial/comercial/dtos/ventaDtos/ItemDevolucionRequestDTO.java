package com.appcomercial.comercial.dtos.ventaDtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemDevolucionRequestDTO(
        @NotNull(message = "El ID del producto es obligatorio")
        UUID productoId,

        @NotNull(message = "La cantidad a devolver es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero")
        BigDecimal cantidad
) {
}
