package com.appcomercial.comercial.exceptions;

// Para conflictos (ej: CUIT duplicado) (409)
public class ConflictException extends AppComercialException {
    public ConflictException(String message) {
        super(message);
    }
}