package com.coworkhub.business.exception;

import lombok.Getter;

// Base de todas las excepciones de negocio. "code" viaja al cuerpo de error (ej: RN-01)
@Getter
public abstract class BusinessException extends RuntimeException {
    private final String code;

    protected BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }
}