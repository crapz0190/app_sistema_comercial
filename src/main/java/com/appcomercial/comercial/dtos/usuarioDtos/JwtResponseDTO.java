package com.appcomercial.comercial.dtos.usuarioDtos;

import java.util.Set;

public record JwtResponseDTO(
        String token,
        String username,
        Set<String> roles
) {
}
