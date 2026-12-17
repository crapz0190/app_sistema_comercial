package com.appcomercial.comercial.dtos.proveedorDtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProveedorUpdateRequestDTO(
        // Protege contra desbordamientos en la columna VARCHAR(20) de la BD
        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
        String telefono,

        // Valida el formato y protege la columna VARCHAR(100)
        @Size(max = 100, message = "El email no puede superar los 100 caracteres")
        @NotBlank(message = "El email es obligatorio")
        @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,4}$",
                message = "El formato del email es inválido")
        String email,

        Boolean estaActivo
) {
}
