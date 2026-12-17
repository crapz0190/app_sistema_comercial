package com.appcomercial.comercial.dtos.productoPromocionalDtos;

import java.util.UUID;

public record ProductoInactivoResponseDTO(
        UUID id,
        String nombre,
        String codigoBarras,
        boolean estaActivo
) {
}
