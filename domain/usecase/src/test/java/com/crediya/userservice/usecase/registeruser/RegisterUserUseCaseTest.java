package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.BusinessRuleException;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.LoggerContext;
import com.crediya.userservice.model.user.vo.Salary;
import com.crediya.userservice.usecase.registeruser.command.RegisterUserCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private RolRepository rolRepository;
    
    @Mock
    private LoggerPort logger;
    
    private RegisterUserUseCase registerUserUseCase;
    private RegisterUserCommand validCommand;
    private Rol validRole;
    private User createdUser;

    @BeforeEach
    void setUp() {
        registerUserUseCase = new RegisterUserUseCase(userRepository, rolRepository, logger);
        
        validCommand = RegisterUserCommand.builder()
                .firstName("Juan")
                .lastName("Pérez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Calle 123")
                .phone("3001234567")
                .email("juan@example.com")
                .documento("12345678")
                .baseSalary(BigDecimal.valueOf(3000000))
                .rol(1)
                .build();
                
        validRole = Rol.builder()
                .id(1)
                .name("CLIENTE")
                .description("Cliente role")
                .buildFromExisting();
                
        createdUser = User.builder()
                .id(UUID.randomUUID())
                .firstName("Juan")
                .lastName("Pérez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Calle 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .documento("12345678")
                .baseSalary(new Salary(BigDecimal.valueOf(3000000)))
                .rol(validRole)
                .buildFromExisting();
    }

    @Test
    void shouldRegisterUserSuccessfully_WhenAllDataIsValid() {
        // Given
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(false));
        when(userRepository.existDocumento("12345678")).thenReturn(Mono.just(false));
        when(rolRepository.getRolById(1)).thenReturn(Mono.just(validRole));
        when(userRepository.saveUser(any(User.class))).thenReturn(Mono.just(createdUser));
        when(userRepository.getUserWithRole(any(UUID.class))).thenReturn(Mono.just(createdUser));
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(validCommand))
                .expectNextMatches(user -> 
                    user.getFirstName().equals("Juan") &&
                    user.getEmail().getValue().equals("juan@example.com") &&
                    user.getDocumento().equals("12345678")
                )
                .verifyComplete();
                
        verify(userRepository).existEmail("juan@example.com");
        verify(userRepository).existDocumento("12345678");
        verify(rolRepository).getRolById(1);
        verify(userRepository).saveUser(any(User.class));
        verify(userRepository).getUserWithRole(any(UUID.class));
    }

    @Test
    void shouldFailWhenEmailAlreadyExists() {
        // Given
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(true));
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(validCommand))
                .expectErrorMatches(error -> 
                    error instanceof BusinessRuleException &&
                    error.getMessage().contains("Email already exists")
                )
                .verify();
                
        verify(userRepository).existEmail("juan@example.com");
        verify(userRepository, never()).existDocumento(anyString());
        verify(rolRepository, never()).getRolById(anyInt());
    }

    @Test
    void shouldFailWhenDocumentAlreadyExists() {
        // Given
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(false));
        when(userRepository.existDocumento("12345678")).thenReturn(Mono.just(true));
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(validCommand))
                .expectErrorMatches(error -> 
                    error instanceof BusinessRuleException &&
                    error.getMessage().contains("Document ID already exists")
                )
                .verify();
                
        verify(userRepository).existEmail("juan@example.com");
        verify(userRepository).existDocumento("12345678");
        verify(rolRepository, never()).getRolById(anyInt());
    }

    @Test
    void shouldFailWhenRoleNotFound() {
        // Given
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(false));
        when(userRepository.existDocumento("12345678")).thenReturn(Mono.just(false));
        when(rolRepository.getRolById(1)).thenReturn(Mono.empty());
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(validCommand))
                .expectErrorMatches(error -> 
                    error instanceof DomainValidationException &&
                    error.getMessage().contains("Rol no encontrado")
                )
                .verify();
                
        verify(rolRepository).getRolById(1);
        verify(userRepository, never()).saveUser(any());
    }

    @Test
    void shouldFailWhenUserBuilderValidationFails() {
        // Given
        RegisterUserCommand invalidCommand = RegisterUserCommand.builder()
                .firstName(null) // Invalid
                .lastName("Pérez")
                .email("juan@example.com")
                .baseSalary(BigDecimal.valueOf(3000000))
                .rol(1)
                .build();
                
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(false));
        when(userRepository.existDocumento(any())).thenReturn(Mono.just(false));
        when(rolRepository.getRolById(1)).thenReturn(Mono.just(validRole));
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(invalidCommand))
                .expectErrorMatches(error -> 
                    error instanceof DomainValidationException &&
                    error.getMessage().contains("First name is required")
                )
                .verify();
    }

    @Test
    void shouldHandleRepositoryErrors() {
        // Given
        when(userRepository.existEmail("juan@example.com")).thenReturn(Mono.just(false));
        when(userRepository.existDocumento("12345678")).thenReturn(Mono.just(false));
        when(rolRepository.getRolById(1)).thenReturn(Mono.just(validRole));
        when(userRepository.saveUser(any(User.class))).thenReturn(Mono.error(new RuntimeException("DB Error")));
        
        // When & Then
        StepVerifier.create(registerUserUseCase.execute(validCommand))
                .expectError(RuntimeException.class)
                .verify();
    }
}