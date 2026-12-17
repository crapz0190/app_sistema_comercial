package com.appcomercial.comercial.dtos.ventaDtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FiltroMesAnioDTO(
        @NotNull(message = "El mes es obligatorio")
        @Min(value = 1, message = "El mes debe ser mayor o igual a 1")
        @Max(value = 12, message = "El mes debe ser menor o igual a 12")
        Integer mes,

        @NotNull(message = "El año es obligatorio")
        @Min(value = 2020, message = "El año ingresado no es válido") // Ajusta el año mínimo según tu negocio
        Integer anio
) {
}
