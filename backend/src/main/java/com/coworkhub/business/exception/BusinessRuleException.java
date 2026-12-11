package com.coworkhub.business.exception;

// Violación de una regla de negocio RN-xx
public class BusinessRuleException extends BusinessException {
    public BusinessRuleException(String ruleCode, String message) {
        super(ruleCode, message);
    }
}