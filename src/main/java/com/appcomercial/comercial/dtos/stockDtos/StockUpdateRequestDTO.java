package com.appcomercial.comercial.dtos.stockDtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record StockUpdateRequestDTO(
        @NotNull(message = "El stock mínimo es obligatorio")
        @DecimalMin(value = "0.0", message = "El stock mínimo no puede ser negativo")
        BigDecimal stockMinimo,

        @NotNull(message = "El stock máximo es obligatorio")
        @DecimalMin(value = "0.0", message = "El stock máximo no puede ser negativo")
        BigDecimal stockMaximo
) {
    // Constructor compacto para validación cruzada defensiva
    public StockUpdateRequestDTO {
        if (stockMinimo != null && stockMaximo != null && stockMaximo.compareTo(stockMinimo) < 0) {
            throw new IllegalArgumentException("El stock máximo no puede ser menor que el stock mínimo");
        }
    }
}
