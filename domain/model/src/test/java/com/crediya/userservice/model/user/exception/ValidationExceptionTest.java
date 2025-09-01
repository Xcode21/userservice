package com.crediya.userservice.model.user.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class ValidationExceptionTest {

    @Test
    void shouldCreateValidationExceptionWithErrorCodeAndMessage() {
        String message = "Test validation error";
        
        ValidationException exception = new ValidationException(DomainErrorCode.INVALID_USER_DATA, message);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.INVALID_USER_DATA);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldCreateInvalidEmailFormatException() {
        String email = "invalid-email";
        
        ValidationException exception = ValidationException.invalidEmailFormat(email);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.INVALID_EMAIL_FORMAT);
        assertThat(exception.getMessage()).contains("Invalid email format");
        assertThat(exception.getMessage()).contains(email);
    }

    @Test
    void shouldCreateInvalidSalaryRangeException() {
        double salary = 20000000.50;
        
        ValidationException exception = ValidationException.invalidSalaryRange(salary);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.INVALID_SALARY_RANGE);
        assertThat(exception.getMessage()).contains("Salary must be between 0 and 15,000,000");
        assertThat(exception.getMessage()).contains("20000000.50");
    }

    @Test
    void shouldCreateInvalidDocumentFormatException() {
        String document = "ABC123";
        
        ValidationException exception = ValidationException.invalidDocumentFormat(document);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.INVALID_DOCUMENT_FORMAT);
        assertThat(exception.getMessage()).contains("Document ID must have 8 digits followed by 1 letter");
        assertThat(exception.getMessage()).contains(document);
    }

    @Test
    void shouldCreateInvalidUserDataException() {
        String details = "Name cannot be empty";
        
        ValidationException exception = ValidationException.invalidUserData(details);
        
        assertThat(exception.getErrorCode()).isEqualTo(DomainErrorCode.INVALID_USER_DATA);
        assertThat(exception.getMessage()).contains("Invalid user data provided");
        assertThat(exception.getMessage()).contains(details);
    }

    @Test
    void shouldInheritFromDomainException() {
        ValidationException exception = ValidationException.invalidUserData("test");
        
        assertThat(exception).isInstanceOf(DomainException.class);
    }
}