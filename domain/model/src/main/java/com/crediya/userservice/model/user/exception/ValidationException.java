package com.crediya.userservice.model.user.exception;

public class ValidationException extends DomainException {
    
    public ValidationException(DomainErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public static ValidationException invalidEmailFormat(String email) {
        return new ValidationException(
            DomainErrorCode.INVALID_EMAIL_FORMAT,
            String.format(DomainErrorCode.INVALID_EMAIL_FORMAT.getDefaultMessage()+": %s", email)
        );
    }
    
    public static ValidationException invalidSalaryRange(double salary) {
        return new ValidationException(
            DomainErrorCode.INVALID_SALARY_RANGE, 
            String.format(DomainErrorCode.INVALID_SALARY_RANGE.getDefaultMessage()+ ": %.2f.", salary)
        );
    }
    
    public static ValidationException invalidDocumentFormat(String documentId) {
        return new ValidationException(
            DomainErrorCode.INVALID_DOCUMENT_FORMAT, 
            String.format(DomainErrorCode.INVALID_DOCUMENT_FORMAT.getDefaultMessage()+ ": %s.", documentId)
        );
    }
    
    public static ValidationException invalidUserData(String details) {
        return new ValidationException(
            DomainErrorCode.INVALID_USER_DATA, 
            String.format(DomainErrorCode.INVALID_USER_DATA.getDefaultMessage()+": %s", details)
        );
    }

}