package com.appcomercial.comercial.exceptions;

// Para reglas de negocio (ej: stock insuficiente) (422)
public class BusinessRuleException extends AppComercialException {
    public BusinessRuleException(String message) {
        super(message);
    }
}