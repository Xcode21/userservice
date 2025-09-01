package com.crediya.userservice.model.user.exception;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class EntityNotFoundExceptionTest {

    @Test
    void shouldCreateEntityNotFoundExceptionWithErrorCodeAndMessage() {
        String message = "Entity not found";
        
        EntityNotFoundException exception = new EntityNotFoundException(DomainErrorCode.USER_NOT_FOUND, message);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.USER_NOT_FOUND);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldCreateUserNotFoundByIdException() {
        UUID userId = UUID.randomUUID();
        
        EntityNotFoundException exception = EntityNotFoundException.userNotFoundById(userId);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.USER_NOT_FOUND);
        assertThat(exception.getMessage()).contains("User not found");
        assertThat(exception.getMessage()).contains("with ID: " + userId);
    }

    @Test
    void shouldCreateUserNotFoundByEmailException() {
        String email = "test@example.com";
        
        EntityNotFoundException exception = EntityNotFoundException.userNotFoundByEmail(email);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.USER_NOT_FOUND);
        assertThat(exception.getMessage()).contains("User not found");
        assertThat(exception.getMessage()).contains("with Email: " + email);
    }

    @Test
    void shouldCreateUserNotFoundByDocumentException() {
        String document = "12345678";
        
        EntityNotFoundException exception = EntityNotFoundException.userNotFoundByDocument(document);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.USER_NOT_FOUND);
        assertThat(exception.getMessage()).contains("User not found");
        assertThat(exception.getMessage()).contains("with Document: " + document);
    }

    @Test
    void shouldCreateModelNotFoundExceptionWithModelType() {
        String modelType = "Role";
        
        EntityNotFoundException exception = EntityNotFoundException.modelNotFound(modelType);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.MODEL_NOT_FOUND);
        assertThat(exception.getMessage()).contains("Model not found");
        assertThat(exception.getMessage()).contains(modelType);
    }

    @Test
    void shouldInheritFromDomainException() {
        EntityNotFoundException exception = EntityNotFoundException.userNotFoundByEmail("test@example.com");
        
        assertThat(exception).isInstanceOf(DomainException.class);
    }
}