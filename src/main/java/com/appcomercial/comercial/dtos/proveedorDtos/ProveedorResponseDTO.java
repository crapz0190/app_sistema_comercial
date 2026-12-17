package com.appcomercial.comercial.dtos.proveedorDtos;

import java.util.UUID;

public record ProveedorResponseDTO(
        UUID id,
        String razonSocial,
        String cuit,
        String telefono,
        String email,
        Boolean estaActivo
) {
}
