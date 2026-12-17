package com.appcomercial.comercial.dtos.productoPromocionalDtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoPromocionDetalleRequestDTO(
        @NotNull(message = "El ID del producto asociado es obligatorio")
        UUID productoAsociadoId,

        @NotNull(message = "La cantidad es obligatoria")
        @DecimalMin(value = "0.001", message = "La cantidad incluida debe ser mayor a cero")
        BigDecimal cantidadIncluida
) {
}
