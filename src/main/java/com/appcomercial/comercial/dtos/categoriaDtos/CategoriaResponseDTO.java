package com.appcomercial.comercial.dtos.categoriaDtos;

import java.util.UUID;

public record CategoriaResponseDTO(
        UUID id,
        String nombre,
        UUID padreId,
        String padreNombre
) {
}
