package com.crediya.userservice.model.user.exception;

public class EntityNotFoundException extends DomainException {
    
    public EntityNotFoundException(DomainErrorCode errorCode, String message) {
        super(errorCode, message);
    }
    
    public static EntityNotFoundException userNotFoundById(java.util.UUID id) {
        return new EntityNotFoundException(
            DomainErrorCode.USER_NOT_FOUND, 
            String.format(DomainErrorCode.USER_NOT_FOUND.getDefaultMessage()+" with ID: %s", id)
        );
    }
    
    public static EntityNotFoundException userNotFoundByEmail(String email) {
        return new EntityNotFoundException(
            DomainErrorCode.USER_NOT_FOUND, 
            String.format(DomainErrorCode.USER_NOT_FOUND.getDefaultMessage()+" with Email: %s", email)
        );
    }
    
    public static EntityNotFoundException userNotFoundByDocument(String documentId) {
        return new EntityNotFoundException(
            DomainErrorCode.USER_NOT_FOUND,
            String.format(DomainErrorCode.USER_NOT_FOUND.getDefaultMessage()+" with Document: %s", documentId)
        );
    }
    
    public static EntityNotFoundException modelNotFound(String modelType) {
        return new EntityNotFoundException(
            DomainErrorCode.MODEL_NOT_FOUND, 
            String.format(DomainErrorCode.MODEL_NOT_FOUND.getDefaultMessage()+": %s", modelType)
        );
    }
}