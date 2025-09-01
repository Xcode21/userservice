package com.crediya.userservice.model.user.exception;

public class BusinessRuleException extends DomainException {
    
    public BusinessRuleException(DomainErrorCode errorCode, String message) {
        super(errorCode, message);
    }
    
    public BusinessRuleException(DomainErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    public static BusinessRuleException emailAlreadyExists(String email) {
        return new BusinessRuleException(
            DomainErrorCode.EMAIL_ALREADY_EXISTS, 
            String.format(DomainErrorCode.EMAIL_ALREADY_EXISTS.getDefaultMessage()+": %s", email)
        );
    }
    
    public static BusinessRuleException documentAlreadyExists(String documentId) {
        return new BusinessRuleException(
            DomainErrorCode.DOCUMENT_ALREADY_EXISTS, 
            String.format(DomainErrorCode.DOCUMENT_ALREADY_EXISTS.getDefaultMessage()+": %s" , documentId)
        );
    }

}