package com.appcomercial.comercial.dtos.categoriaDtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CategoriaRequestDTO(
        @NotBlank(message = "El nombre de la categoría es obligatorio")
        @Size(min = 3, max = 200, message = "El nombre debe tener entre 3 y 200 caracteres")
        String nombre,

        // No ponemos @NotNull aquí porque si es null,
        // significa que es una categoría RAÍZ (sin padre)
        UUID padreId
) {
}
