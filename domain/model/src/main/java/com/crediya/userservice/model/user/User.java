package com.crediya.userservice.model.user;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.Salary;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    private final UUID id;
    private final String firstName;
    private final String lastName;
    private final LocalDate birthDate;
    private final String address;
    private final String phone;
    private final Email email;
    private final String documento;
    private final Salary baseSalary;
    private final Rol rol;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static User createNew(String firstName, String lastName, LocalDate birthDate,
                                 String address, String phone, Email email, String documento,
                                 Salary baseSalary, Rol rol) {
        return User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .birthDate(birthDate)
                .address(address)
                .phone(phone)
                .email(email)
                .documento(documento)
                .baseSalary(baseSalary)
                .rol(rol)
                .build();
    }

    private static void validateMandatoryData(String firstName, String lastName, Email email, Salary baseSalary) {
        if (firstName == null || firstName.isBlank())
            throw new DomainValidationException("First name is required");
        if (lastName == null || lastName.isBlank())
            throw new DomainValidationException("Last name is required");
        if (email == null)
            throw new DomainValidationException("Email is required");
        if (baseSalary == null || baseSalary.getValue().doubleValue() <= 0)
            throw new DomainValidationException("Base salary must be greater than 0");
    }

    // Builder Pattern con validación automática
    public static UserBuilder builder() {
        return new UserBuilder();
    }
    
    public static class UserBuilder {
        private UUID id;
        private String firstName;
        private String lastName;
        private LocalDate birthDate;
        private String address;
        private String phone;
        private Email email;
        private String documento;
        private Salary baseSalary;
        private Rol rol;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        
        private UserBuilder() {}
        
        public UserBuilder id(UUID id) {
            this.id = id;
            return this;
        }
        
        public UserBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        
        public UserBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        
        public UserBuilder birthDate(LocalDate birthDate) {
            this.birthDate = birthDate;
            return this;
        }
        
        public UserBuilder address(String address) {
            this.address = address;
            return this;
        }
        
        public UserBuilder phone(String phone) {
            this.phone = phone;
            return this;
        }
        
        public UserBuilder email(Email email) {
            this.email = email;
            return this;
        }
        
        public UserBuilder documento(String documento) {
            this.documento = documento;
            return this;
        }
        
        public UserBuilder baseSalary(Salary baseSalary) {
            this.baseSalary = baseSalary;
            return this;
        }
        
        public UserBuilder rol(Rol rol) {
            this.rol = rol;
            return this;
        }
        
        public UserBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }
        
        public UserBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }
        
        public User build() {
            // Para nuevos usuarios - aplicar validaciones y timestamps
            // ID será null porque se genera automáticamente en la BD
            validateMandatoryData(firstName, lastName, email, baseSalary);
            return new User(
                null, // ID se genera automáticamente en BD
                firstName, lastName, birthDate, address, phone, email, documento, baseSalary, rol,
                this.createdAt != null ? this.createdAt : LocalDateTime.now(),
                this.updatedAt != null ? this.updatedAt : LocalDateTime.now()
            );
        }
        
        public User buildFromExisting() {
            // Para usuarios existentes - sin validación
            return new User(id, firstName, lastName, birthDate, address, phone, email, documento, baseSalary, rol, createdAt, updatedAt);
        }
    }

}
