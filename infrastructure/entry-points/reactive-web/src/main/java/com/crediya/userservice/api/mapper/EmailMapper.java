package com.crediya.userservice.api.mapper;

import com.crediya.userservice.model.user.exception.ValidationException;
import com.crediya.userservice.model.user.vo.Email;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface EmailMapper {
    @Named("stringToEmail")
    default Email stringToEmail(String email) {
        try {
            return email != null ? new Email(email) : null;
        } catch (IllegalArgumentException e) {
            throw ValidationException.invalidUserData("Email inválido: " + email);
        }
    }

    @Named("emailToString")
    default String emailToString(Email email) {
        return email != null ? email.getValue() : null;
    }
}
