package com.appcomercial.comercial.dtos.productoGeneralDtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoBaseRequestDTO(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotNull(message = "El precio de costo es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio de costo no puede ser negativo")
        BigDecimal precioCosto,

        @NotNull(message = "El precio en efectivo es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio efectivo no puede ser negativo")
        BigDecimal precioEfectivo,

        @NotNull(message = "El porcentaje de recargo es obligatorio")
        @DecimalMin(value = "0.0", message = "El recargo no puede ser negativo")
        BigDecimal porcentajeRecargoCredito,

        @NotNull(message = "El porcentaje de recargo es obligatorio")
        @DecimalMin(value = "0.0", message = "El recargo no puede ser negativo")
        BigDecimal porcentajeRecargoDebito,

        @NotNull(message = "El porcentaje de IVA es obligatorio")
        @DecimalMin(value = "0.0", message = "El IVA no puede ser negativo")
        BigDecimal porcentajeIva,

        @NotNull(message = "La categoría es obligatoria")
        UUID categoriaId,

        @NotBlank(message = "El código de barras es obligatorio")
        String codigoBarras
) {
}
