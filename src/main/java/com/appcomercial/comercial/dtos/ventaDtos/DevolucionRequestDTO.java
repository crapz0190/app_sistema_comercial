package com.appcomercial.comercial.dtos.ventaDtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record DevolucionRequestDTO(
        @NotNull(message = "El ID de la venta original es obligatorio")
        UUID ventaId,

        @NotEmpty(message = "Debe especificar al menos un producto para devolver")
        @Valid
        List<ItemDevolucionRequestDTO> items
) {
}
