package com.appcomercial.comercial.exceptions;

// Para cuando el recurso no existe (404)
public class ResourceNotFoundException extends AppComercialException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}