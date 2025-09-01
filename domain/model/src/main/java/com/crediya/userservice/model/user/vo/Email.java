package com.crediya.userservice.model.user.vo;

import com.crediya.userservice.model.user.exception.ValidationException;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.regex.Pattern;

@Data
@EqualsAndHashCode
@Builder
public class Email {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    private final String value;
    
    public Email(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw ValidationException.invalidUserData("Email cannot be null or empty");
        }
        
        String cleanEmail = email.trim().toLowerCase();
        
        if (!EMAIL_PATTERN.matcher(cleanEmail).matches()) {
            throw ValidationException.invalidEmailFormat(email);
        }
        
        this.value = cleanEmail;
    }
    
    @Override
    public String toString() {
        return value;
    }
}