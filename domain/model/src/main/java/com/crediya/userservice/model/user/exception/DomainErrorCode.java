package com.crediya.userservice.model.user.exception;

public enum DomainErrorCode {
    
    // Validation Errors (USER-VAL-XXX)
    INVALID_EMAIL_FORMAT("USER-VAL-001", "Invalid email format"),
    INVALID_SALARY_RANGE("USER-VAL-002", "Salary must be between 0 and 15,000,000"),
    INVALID_DOCUMENT_FORMAT("USER-VAL-003", "Document ID must have 8 digits followed by 1 letter"),
    INVALID_USER_DATA("USER-VAL-004", "Invalid user data provided"),
    INVALID_NAME_FORMAT("USER-VAL-005", "Invalid name format"),
    
    // Business Rule Violations (USER-BUS-XXX)
    EMAIL_ALREADY_EXISTS("USER-BUS-001", "Email already exists in the system"),
    DOCUMENT_ALREADY_EXISTS("USER-BUS-002", "Document ID already exists in the system"),
    USER_ALREADY_EXISTS("USER-BUS-003", "User already exists in the system"),
    DUPLICATE_USER_DATA("USER-BUS-004", "Duplicate user data detected"),
    
    // Entity Not Found Errors (USER-ENT-XXX)
    USER_NOT_FOUND("USER-ENT-001", "User not found"),
    MODEL_NOT_FOUND("USER-ENT-002", "Model not found"),
    
    // General Domain Errors (USER-DOM-XXX)
    DOMAIN_VALIDATION_ERROR("USER-DOM-001", "Domain validation failed"),
    BUSINESS_RULE_VIOLATION("USER-DOM-002", "Business rule violation");
    
    private final String code;
    private final String defaultMessage;
    
    DomainErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDefaultMessage() {
        return defaultMessage;
    }
}