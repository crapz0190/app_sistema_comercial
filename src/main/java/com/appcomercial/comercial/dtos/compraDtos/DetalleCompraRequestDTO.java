package com.appcomercial.comercial.dtos.compraDtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleCompraRequestDTO(
        @NotNull(message = "El ID del producto es obligatorio")
        UUID productoId,

        @NotNull(message = "La cantidad es obligatoria")
        @DecimalMin(value = "0.001", message = "La cantidad comprada debe ser mayor a cero")
        BigDecimal cantidad,

        @NotNull(message = "El precio de costo es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio de costo debe ser mayor a cero")
        BigDecimal precioCosto, // Precio SIN IVA

        @NotNull(message = "El porcentaje de IVA es obligatorio")
        @DecimalMin(value = "0.00", message = "El porcentaje de IVA no puede ser negativo")
        BigDecimal porcentajeIva // Ej: 21.00 o 10.50
) {
}
