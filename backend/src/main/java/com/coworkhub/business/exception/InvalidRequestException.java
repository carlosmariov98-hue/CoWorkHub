package com.coworkhub.business.exception;

// Datos inválidos que no se pueden validar con anotaciones (ej: comparar dos campos)
public class InvalidRequestException extends BusinessException {
    public InvalidRequestException(String message) {
        super("VALIDACION", message);
    }
}