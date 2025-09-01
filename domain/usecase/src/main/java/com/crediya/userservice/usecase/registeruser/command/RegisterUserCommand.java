package com.crediya.userservice.usecase.registeruser.command;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class RegisterUserCommand {
    String firstName;
    String lastName;
    LocalDate birthDate;
    String address;
    String phone;
    String email;
    String documento;
    BigDecimal baseSalary;
    Integer rol;
}