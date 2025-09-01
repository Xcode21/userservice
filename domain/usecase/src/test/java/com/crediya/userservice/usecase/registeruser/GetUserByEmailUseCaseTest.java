package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.model.user.exception.ValidationException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.LoggerContext;
import com.crediya.userservice.model.user.vo.Salary;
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
class GetUserByEmailUseCaseTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private LoggerPort logger;
    
    private GetUserByEmailUseCase getUserByEmailUseCase;
    private User existingUser;

    @BeforeEach
    void setUp() {
        getUserByEmailUseCase = new GetUserByEmailUseCase(userRepository, logger);
        
        Rol role = Rol.builder()
                .id(1)
                .name("CLIENTE")
                .description("Cliente role")
                .buildFromExisting();
        
        existingUser = User.builder()
                .id(UUID.randomUUID())
                .firstName("Juan")
                .lastName("Pérez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Calle 123")
                .phone("3001234567")
                .email(new Email("juan@example.com"))
                .documento("12345678")
                .baseSalary(new Salary(BigDecimal.valueOf(3000000)))
                .rol(role)
                .buildFromExisting();
    }

    @Test
    void shouldReturnUserWhenEmailExists() {
        // Given
        String email = "juan@example.com";
        when(userRepository.getUser(email)).thenReturn(Mono.just(existingUser));
        
        // When & Then
        StepVerifier.create(getUserByEmailUseCase.execute(email))
                .expectNextMatches(user -> 
                    user.getEmail().getValue().equals("juan@example.com") &&
                    user.getFirstName().equals("Juan") &&
                    user.getDocumento().equals("12345678")
                )
                .verifyComplete();
                
        verify(userRepository).getUser(email);
        verify(logger).info(eq("Iniciando Obtener usuario por Email"), any(LoggerContext.class));
        verify(logger).info(contains("Usuario encontrado"), any(LoggerContext.class));
    }

    @Test
    void shouldFailWhenEmailNotFound() {
        // Given
        String email = "notfound@example.com";
        when(userRepository.getUser(email)).thenReturn(Mono.empty());
        
        // When & Then
        StepVerifier.create(getUserByEmailUseCase.execute(email))
                .expectErrorMatches(error -> 
                    error instanceof EntityNotFoundException &&
                    error.getMessage().contains("User not found") &&
                    error.getMessage().contains("with Email: " + email)
                )
                .verify();
                
        verify(userRepository).getUser(email);
        verify(logger).info(eq("Iniciando Obtener usuario por Email"), any(LoggerContext.class));
        verify(logger, never()).info(contains("Usuario encontrado"), any(LoggerContext.class));
    }

    @Test
    void shouldFailWhenEmailFormatIsInvalid() {
        // Given
        String invalidEmail = "invalid-email";
        
        // When & Then
        StepVerifier.create(getUserByEmailUseCase.execute(invalidEmail))
                .expectErrorMatches(error -> 
                    error instanceof ValidationException &&
                    error.getMessage().contains("Invalid email format")
                )
                .verify();
                
        verify(userRepository, never()).getUser(anyString());
    }

    @Test
    void shouldHandleRepositoryErrors() {
        // Given
        String email = "juan@example.com";
        RuntimeException dbError = new RuntimeException("Database connection failed");
        when(userRepository.getUser(email)).thenReturn(Mono.error(dbError));
        
        // When & Then
        StepVerifier.create(getUserByEmailUseCase.execute(email))
                .expectError(RuntimeException.class)
                .verify();
                
        verify(userRepository).getUser(email);
        verify(logger).info(eq("Iniciando Obtener usuario por Email"), any(LoggerContext.class));
        verify(logger).error(contains("Error al obtener user con email"), any(), any(LoggerContext.class));
    }

    @Test
    void shouldLogWithCorrectContext() {
        // Given
        String email = "juan@example.com";
        when(userRepository.getUser(email)).thenReturn(Mono.just(existingUser));
        
        // When
        StepVerifier.create(getUserByEmailUseCase.execute(email))
                .expectNext(existingUser)
                .verifyComplete();
        
        // Then - Verify logger context
        verify(logger).info(eq("Iniciando Obtener usuario por Email"), argThat(context -> 
            context.getUserId().equals(email) &&
            context.getOperation().equals("OBTENER_USER")
        ));
    }
}