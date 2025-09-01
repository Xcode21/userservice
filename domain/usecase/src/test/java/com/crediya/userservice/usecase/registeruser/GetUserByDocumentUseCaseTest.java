package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.EntityNotFoundException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUserByDocumentUseCaseTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private LoggerPort logger;
    
    private GetUserByDocumentUseCase getUserByDocumentUseCase;
    private User existingUser;

    @BeforeEach
    void setUp() {
        getUserByDocumentUseCase = new GetUserByDocumentUseCase(userRepository, logger);
        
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
    void shouldReturnUserWhenDocumentExists() {
        // Given
        String document = "12345678";
        when(userRepository.getUserByDocument(document)).thenReturn(Mono.just(existingUser));
        
        // When & Then
        StepVerifier.create(getUserByDocumentUseCase.execute(document))
                .expectNextMatches(user -> 
                    user.getDocumento().equals("12345678") &&
                    user.getFirstName().equals("Juan") &&
                    user.getEmail().getValue().equals("juan@example.com")
                )
                .verifyComplete();
                
        verify(userRepository).getUserByDocument(document);
        verify(logger).info(eq("Iniciando Obtener usuario por Documento"), any(LoggerContext.class));
        verify(logger).info(contains("Usuario encontrado"), any(LoggerContext.class));
    }

    @Test
    void shouldFailWhenDocumentNotFound() {
        // Given
        String document = "99999999";
        when(userRepository.getUserByDocument(document)).thenReturn(Mono.empty());
        
        // When & Then
        StepVerifier.create(getUserByDocumentUseCase.execute(document))
                .expectErrorMatches(error -> 
                    error instanceof EntityNotFoundException &&
                    error.getMessage().contains("User not found") &&
                    error.getMessage().contains("with Document: " + document)
                )
                .verify();
                
        verify(userRepository).getUserByDocument(document);
        verify(logger).info(eq("Iniciando Obtener usuario por Documento"), any(LoggerContext.class));
        verify(logger, never()).info(contains("Usuario encontrado"), any(LoggerContext.class));
    }

    @Test
    void shouldHandleRepositoryErrors() {
        // Given
        String document = "12345678";
        RuntimeException dbError = new RuntimeException("Database connection failed");
        when(userRepository.getUserByDocument(document)).thenReturn(Mono.error(dbError));
        
        // When & Then
        StepVerifier.create(getUserByDocumentUseCase.execute(document))
                .expectError(RuntimeException.class)
                .verify();
                
        verify(userRepository).getUserByDocument(document);
        verify(logger).info(eq("Iniciando Obtener usuario por Documento"), any(LoggerContext.class));
        verify(logger).error(contains("Error al obtener user"), any(), any(LoggerContext.class));
    }

    @Test
    void shouldLogWithCorrectContext() {
        // Given
        String document = "12345678";
        when(userRepository.getUserByDocument(document)).thenReturn(Mono.just(existingUser));
        
        // When
        StepVerifier.create(getUserByDocumentUseCase.execute(document))
                .expectNext(existingUser)
                .verifyComplete();
        
        // Then
        verify(logger).info(eq("Iniciando Obtener usuario por Documento"), argThat(context -> 
            context.getUserId().equals(document) &&
            context.getOperation().equals("OBTENER_USER_DOCUMENTO")
        ));
    }
}