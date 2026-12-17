package com.appcomercial.comercial.dtos.ventaDtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record FiltroRangoFechaDTO(
        @NotNull(message = "La fecha de inicio es obligatoria")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime inicio,

        @NotNull(message = "La fecha de fin es obligatoria")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime fin
) {
    // Spring Validation ejecutará este método automáticamente
    @AssertTrue(message = "La fecha de fin debe ser igual o posterior a la fecha de inicio")
    private boolean isRangoValido() {
        // Si alguna es nula, dejamos que @NotNull haga su trabajo y no rompemos esta validación
        if (inicio == null || fin == null) {
            return true;
        }
        return !fin.isBefore(inicio);
    }
}
