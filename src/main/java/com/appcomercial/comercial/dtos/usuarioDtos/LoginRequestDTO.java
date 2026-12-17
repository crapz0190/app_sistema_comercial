package com.appcomercial.comercial.dtos.usuarioDtos;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "El usuario o email es obligatorio")
        String identifier,
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
