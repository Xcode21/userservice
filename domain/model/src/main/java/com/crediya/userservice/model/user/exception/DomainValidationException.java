package com.crediya.userservice.model.user.exception;

public class DomainValidationException extends DomainException {
    
    public DomainValidationException(String message) {
        super(DomainErrorCode.DOMAIN_VALIDATION_ERROR, message);
    }

    protected DomainValidationException(String message, Throwable cause) {
        super(DomainErrorCode.DOMAIN_VALIDATION_ERROR, message, cause);
    }
    
    protected DomainValidationException(DomainErrorCode errorCode, String message) {
        super(errorCode, message);
    }
    
    protected DomainValidationException(DomainErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}