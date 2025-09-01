package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.LoggerContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExistUserByDocumentUseCaseTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private LoggerPort logger;
    
    private ExistUserByDocumentUseCase existUserByDocumentUseCase;

    @BeforeEach
    void setUp() {
        existUserByDocumentUseCase = new ExistUserByDocumentUseCase(userRepository, logger);
    }

    @Test
    void shouldReturnTrueWhenUserExists() {
        // Given
        String document = "12345678";
        when(userRepository.existDocumento(document)).thenReturn(Mono.just(true));
        
        // When & Then
        StepVerifier.create(existUserByDocumentUseCase.execute(document))
                .expectNext(true)
                .verifyComplete();
                
        verify(userRepository).existDocumento(document);
        verify(logger, atLeast(2)).info(anyString(), any(LoggerContext.class));
    }

    @Test
    void shouldFailWhenUserDoesNotExist() {
        // Given
        String document = "99999999";
        when(userRepository.existDocumento(document)).thenReturn(Mono.just(false));
        
        // When & Then
        StepVerifier.create(existUserByDocumentUseCase.execute(document))
                .expectErrorMatches(error -> 
                    error instanceof EntityNotFoundException &&
                    error.getMessage().contains("User not found") &&
                    error.getMessage().contains("with Document: " + document)
                )
                .verify();
                
        verify(userRepository).existDocumento(document);
        verify(logger, atLeast(2)).info(anyString(), any(LoggerContext.class));
        verify(logger, times(1)).error(anyString(), any(), any(LoggerContext.class));
    }

    @Test
    void shouldTrimDocumentInput() {
        // Given
        String documentWithSpaces = "  12345678  ";
        String trimmedDocument = "12345678";
        when(userRepository.existDocumento(trimmedDocument)).thenReturn(Mono.just(true));
        
        // When & Then
        StepVerifier.create(existUserByDocumentUseCase.execute(documentWithSpaces))
                .expectNext(true)
                .verifyComplete();
                
        verify(userRepository).existDocumento(trimmedDocument);
    }

    @Test
    void shouldHandleRepositoryErrors() {
        // Given
        String document = "12345678";
        RuntimeException dbError = new RuntimeException("Database connection failed");
        when(userRepository.existDocumento(document)).thenReturn(Mono.error(dbError));
        
        // When & Then
        StepVerifier.create(existUserByDocumentUseCase.execute(document))
                .expectError(RuntimeException.class)
                .verify();
                
        verify(userRepository).existDocumento(document);
        verify(logger, atLeast(1)).info(anyString(), any(LoggerContext.class));
        verify(logger, times(1)).error(anyString(), any(), any(LoggerContext.class));
    }

    @Test
    void shouldLogWithCorrectContext() {
        // Given
        String document = "12345678";
        when(userRepository.existDocumento(document)).thenReturn(Mono.just(true));
        
        // When
        StepVerifier.create(existUserByDocumentUseCase.execute(document))
                .expectNext(true)
                .verifyComplete();
        
        // Then - Verify logger context
        verify(logger, atLeast(1)).info(anyString(), argThat(context -> 
            context.getUserId().equals(document) &&
            context.getOperation().equals("VALIDAR_USER")
        ));
    }
}