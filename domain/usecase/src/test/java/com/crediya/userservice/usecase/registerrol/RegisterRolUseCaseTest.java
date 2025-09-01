package com.crediya.userservice.usecase.registerrol;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterRolUseCaseTest {

    @Mock
    private RolRepository rolRepository;
    
    @Mock
    private LoggerPort logger;
    
    private RegisterRolUseCase registerRolUseCase;
    private Rol roleToSave;
    private Rol savedRole;

    @BeforeEach
    void setUp() {
        registerRolUseCase = new RegisterRolUseCase(rolRepository, logger);
        
        roleToSave = Rol.builder()
                .name("CLIENTE")
                .description("Cliente role")
                .build();
                
        savedRole = Rol.builder()
                .id(1)
                .name("CLIENTE")
                .description("Cliente role")
                .buildFromExisting();
    }

    @Test
    void shouldReturnEmptyWhenCalled() {
        // Given - UseCase is not implemented yet
        
        // When & Then
        StepVerifier.create(registerRolUseCase.execute(roleToSave))
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyForAnyRole() {
        // Given
        Rol adminRole = Rol.builder()
                .name("ADMIN")
                .description("Administrator role")
                .build();
        
        // When & Then
        StepVerifier.create(registerRolUseCase.execute(adminRole))
                .verifyComplete();
    }

    @Test
    void shouldReturnEmptyForNullRole() {
        // When & Then
        StepVerifier.create(registerRolUseCase.execute(null))
                .verifyComplete();
    }
}