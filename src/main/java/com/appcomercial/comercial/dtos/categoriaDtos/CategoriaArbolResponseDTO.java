package com.appcomercial.comercial.dtos.categoriaDtos;

import java.util.List;
import java.util.UUID;

public record CategoriaArbolResponseDTO(
        UUID id,
        String nombre,
        List<CategoriaArbolResponseDTO> subcategorias // Se llama a sí mismo para el árbol
) {
}
