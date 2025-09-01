package com.crediya.userservice.model.user.exception;

import lombok.Getter;

@Getter
public abstract class DomainException extends RuntimeException {
    
    private final DomainErrorCode errorCode;
    
    protected DomainException(DomainErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    
    protected DomainException(DomainErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCodeValue() {
        return errorCode.getCode();
    }
}