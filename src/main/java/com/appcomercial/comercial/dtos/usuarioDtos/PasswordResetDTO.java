package com.appcomercial.comercial.dtos.usuarioDtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetDTO(
        @NotBlank(message = "El token es obligatorio") String token,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String nuevaPassword
) {
}