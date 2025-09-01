package com.crediya.userservice.model.user.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class DomainValidationExceptionTest {

    @Test
    void shouldCreateDomainValidationExceptionWithMessage() {
        String message = "Domain validation failed";
        
        DomainValidationException exception = new DomainValidationException(message);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.DOMAIN_VALIDATION_ERROR);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldCreateDomainValidationExceptionWithMessageAndCause() {
        String message = "Domain validation failed";
        RuntimeException cause = new RuntimeException("Root cause");
        
        DomainValidationException exception = new DomainValidationException(message, cause);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.DOMAIN_VALIDATION_ERROR);
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void shouldCreateDomainValidationExceptionWithCustomErrorCode() {
        String message = "Custom validation error";
        DomainErrorCode customErrorCode = DomainErrorCode.INVALID_USER_DATA;
        
        DomainValidationException exception = new DomainValidationException(customErrorCode, message);
        
        assertThat(exception.getErrorCode()).isEqualTo(customErrorCode);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldCreateDomainValidationExceptionWithCustomErrorCodeAndCause() {
        String message = "Custom validation error";
        DomainErrorCode customErrorCode = DomainErrorCode.INVALID_EMAIL_FORMAT;
        RuntimeException cause = new RuntimeException("Root cause");
        
        DomainValidationException exception = new DomainValidationException(customErrorCode, message, cause);
        
        assertThat(exception.getErrorCode()).isEqualTo(customErrorCode);
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void shouldInheritFromDomainException() {
        DomainValidationException exception = new DomainValidationException("test message");
        
        assertThat(exception).isInstanceOf(DomainException.class);
    }

    @Test
    void shouldHandleNullMessage() {
        DomainValidationException exception = new DomainValidationException((String) null);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.DOMAIN_VALIDATION_ERROR);
        assertThat(exception.getMessage()).isNull();
    }
}