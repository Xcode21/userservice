package com.crediya.userservice.model.user;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.Salary;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class UserTest {

    private Rol createAdminRole() {
        return Rol.builder()
                .id(1)
                .name("ADMIN")
                .description("Administrator role")
                .build();
    }
    
    private Rol createClienteRole() {
        return Rol.builder()
                .id(2)
                .name("CLIENTE")
                .description("Client role")
                .build();
    }

    @Test
    void shouldCreateValidUserWhenAllDataIsCorrect() {
        // Test que el usuario se construye correctamente con datos válidos
        assertThatCode(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createClienteRole())
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldCreateUserWithValidData() {
        assertThatCode(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createAdminRole())
                .buildFromExisting()) // Para test sin validaciones
                .doesNotThrowAnyException();
    }

    @Test
    void shouldFailWhenFirstNameIsNull() {
        assertThatThrownBy(() -> User.builder()
                .firstName(null)
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(2000000))
                .rol(createClienteRole())
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("First name is required");
    }

    @Test
    void shouldFailWhenLastNameIsNull() {
        assertThatThrownBy(() -> User.builder()
                .firstName("Juan")
                .lastName(null)
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(2000000))
                .rol(createClienteRole())
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Last name is required");
    }

    @Test
    void shouldFailWhenEmailIsNull() {
        assertThatThrownBy(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(null)
                .baseSalary(new Salary(2000000))
                .rol(createClienteRole())
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Email is required");
    }

    @Test
    void shouldFailWhenBaseSalaryIsNull() {
        assertThatThrownBy(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(null)
                .rol(createClienteRole())
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Base salary must be greater than 0");
    }

    @Test
    void shouldUseCreateNewMethodSuccessfully() {
        assertThatCode(() -> User.createNew(
                "Juan",
                "Pérez", 
                LocalDate.of(1985, 5, 15),
                "Av. Siempre Viva 123",
                "3001234567",
                new Email("juan@example.com"),
                "12345678",
                new Salary(5000000),
                createAdminRole()
        )).doesNotThrowAnyException();
    }

    @Test
    void shouldBuildFromExistingWithoutValidation() {
        assertThatCode(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(1000000))
                .rol(createClienteRole())
                .buildFromExisting()) // Sin validación
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptIdInUserBuilder() {
        UUID testId = UUID.randomUUID();
        
        assertThatCode(() -> User.builder()
                .id(testId)
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createClienteRole())
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptCreatedAtInUserBuilder() {
        LocalDateTime testCreatedAt = LocalDateTime.now();
        
        assertThatCode(() -> User.builder()
                .createdAt(testCreatedAt)
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createClienteRole())
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptUpdatedAtInUserBuilder() {
        LocalDateTime testUpdatedAt = LocalDateTime.now();
        
        assertThatCode(() -> User.builder()
                .updatedAt(testUpdatedAt)
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createClienteRole())
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptNullRolInBuilder() {
        // El rol puede ser null, la validación se hace en el negocio
        assertThatCode(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento("12345678")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(null) // Rol nulo es aceptado
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAcceptNullDocumentoInBuilder() {
        // El documento puede ser null en el builder
        assertThatCode(() -> User.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .documento(null) // Documento nulo es aceptado
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Av. Siempre Viva 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .baseSalary(new Salary(3000000))
                .rol(createClienteRole())
                .build())
                .doesNotThrowAnyException();
    }
}