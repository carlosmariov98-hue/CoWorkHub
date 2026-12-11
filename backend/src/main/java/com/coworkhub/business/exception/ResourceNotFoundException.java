package com.coworkhub.business.exception;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String resource, Long id) {
        super("NO_ENCONTRADO", "No existe " + resource + " con id " + id);
    }
}