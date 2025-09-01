package com.crediya.userservice.model.user.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class BusinessRuleExceptionTest {

    @Test
    void shouldCreateBusinessRuleExceptionWithErrorCodeAndMessage() {
        String message = "Business rule violated";
        
        BusinessRuleException exception = new BusinessRuleException(DomainErrorCode.EMAIL_ALREADY_EXISTS, message);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.EMAIL_ALREADY_EXISTS);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldCreateBusinessRuleExceptionWithCause() {
        String message = "Business rule violated";
        RuntimeException cause = new RuntimeException("Root cause");
        
        BusinessRuleException exception = new BusinessRuleException(DomainErrorCode.EMAIL_ALREADY_EXISTS, message, cause);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.EMAIL_ALREADY_EXISTS);
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void shouldCreateEmailAlreadyExistsException() {
        String email = "test@example.com";
        
        BusinessRuleException exception = BusinessRuleException.emailAlreadyExists(email);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.EMAIL_ALREADY_EXISTS);
        assertThat(exception.getMessage()).contains("Email already exists in the system");
        assertThat(exception.getMessage()).contains(email);
    }

    @Test
    void shouldCreateDocumentAlreadyExistsException() {
        String document = "12345678";
        
        BusinessRuleException exception = BusinessRuleException.documentAlreadyExists(document);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.DOCUMENT_ALREADY_EXISTS);
        assertThat(exception.getMessage()).contains("Document ID already exists in the system");
        assertThat(exception.getMessage()).contains(document);
    }

    @Test
    void shouldInheritFromDomainException() {
        BusinessRuleException exception = BusinessRuleException.emailAlreadyExists("test@example.com");
        
        assertThat(exception).isInstanceOf(DomainException.class);
    }
}