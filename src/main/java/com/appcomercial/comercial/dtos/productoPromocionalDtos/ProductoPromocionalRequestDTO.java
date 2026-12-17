package com.appcomercial.comercial.dtos.productoPromocionalDtos;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseRequestDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record ProductoPromocionalRequestDTO(
        // 1. COMPOSICIÓN: Englobamos los datos básicos aquí
        @NotNull(message = "Los datos básicos son obligatorios")
        @Valid
        ProductoBaseRequestDTO datosBasicos,

        @NotNull(message = "La fecha de inicio es obligatoria")
        @FutureOrPresent(message = "La fecha de inicio no puede ser una fecha pasada")
        LocalDate fechaDesde,

        @NotNull(message = "La fecha de fin es obligatoria")
        LocalDate fechaHasta,

        @NotEmpty(message = "La promoción debe incluir al menos un producto")
        List<ProductoPromocionDetalleRequestDTO> productosIncluidos
) {
}
