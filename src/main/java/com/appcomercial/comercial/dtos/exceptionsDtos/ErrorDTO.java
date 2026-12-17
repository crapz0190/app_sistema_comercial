package com.appcomercial.comercial.dtos.exceptionsDtos;

import java.time.LocalDateTime;

public record ErrorDTO(String mensaje, String codigoError, LocalDateTime timestamp) {
    public ErrorDTO(String mensaje, String codigoError) {
        this(mensaje, codigoError, LocalDateTime.now());
    }
}