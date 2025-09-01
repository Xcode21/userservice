package com.crediya.userservice.usecase.registerrol;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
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
class GetRolByIdUseCaseTest {

    @Mock
    private RolRepository rolRepository;
    
    @Mock
    private LoggerPort logger;
    
    private GetRolByIdUseCase getRolByIdUseCase;
    private Rol existingRole;

    @BeforeEach
    void setUp() {
        getRolByIdUseCase = new GetRolByIdUseCase(rolRepository, logger);
        
        existingRole = Rol.builder()
                .id(1)
                .name("CLIENTE")
                .description("Cliente role")
                .buildFromExisting();
    }

    @Test
    void shouldReturnRoleWhenIdExists() {
        // Given
        Integer roleId = 1;
        when(rolRepository.getRolById(roleId)).thenReturn(Mono.just(existingRole));
        
        // When & Then
        StepVerifier.create(getRolByIdUseCase.execute(roleId))
                .expectNextMatches(role -> 
                    role.getId().equals(1) &&
                    role.getName().equals("CLIENTE") &&
                    role.getDescription().equals("Cliente role")
                )
                .verifyComplete();
                
        verify(rolRepository).getRolById(roleId);
        verify(logger).info(eq("Iniciando Obtener usuario por Id"), any(LoggerContext.class));
        verify(logger).info(contains("Rol: CLIENTE"), any(LoggerContext.class));
    }

    @Test
    void shouldFailWhenRoleNotFound() {
        // Given
        Integer roleId = 999;
        when(rolRepository.getRolById(roleId)).thenReturn(Mono.empty());
        
        // When & Then
        StepVerifier.create(getRolByIdUseCase.execute(roleId))
                .expectErrorMatches(error -> 
                    error instanceof DomainValidationException &&
                    error.getMessage().contains("Rol no encontrado")
                )
                .verify();
                
        verify(rolRepository).getRolById(roleId);
        verify(logger).info(eq("Iniciando Obtener usuario por Id"), any(LoggerContext.class));
        verify(logger, never()).info(contains("Rol:"), any(LoggerContext.class));
    }

    @Test
    void shouldHandleRepositoryErrors() {
        // Given
        Integer roleId = 1;
        RuntimeException dbError = new RuntimeException("Database connection failed");
        when(rolRepository.getRolById(roleId)).thenReturn(Mono.error(dbError));
        
        // When & Then
        StepVerifier.create(getRolByIdUseCase.execute(roleId))
                .expectError(RuntimeException.class)
                .verify();
                
        verify(rolRepository).getRolById(roleId);
        verify(logger).info(eq("Iniciando Obtener usuario por Id"), any(LoggerContext.class));
        verify(logger).error(contains("Error al obtener rol con id: " + roleId), any(), any(LoggerContext.class));
    }

    @Test
    void shouldLogWithCorrectContext() {
        // Given
        Integer roleId = 1;
        when(rolRepository.getRolById(roleId)).thenReturn(Mono.just(existingRole));
        
        // When
        StepVerifier.create(getRolByIdUseCase.execute(roleId))
                .expectNext(existingRole)
                .verifyComplete();
        
        // Then - Verify logger context
        verify(logger).info(eq("Iniciando Obtener usuario por Id"), argThat(context -> 
            context.getUserId().equals("Rol: " + roleId) &&
            context.getOperation().equals("OBTENER_ROL_ID")
        ));
    }

    @Test
    void shouldHandleAdminRole() {
        // Given
        Integer roleId = 2;
        Rol adminRole = Rol.builder()
                .id(2)
                .name("ADMIN")
                .description("Administrator role")
                .buildFromExisting();
        when(rolRepository.getRolById(roleId)).thenReturn(Mono.just(adminRole));
        
        // When & Then
        StepVerifier.create(getRolByIdUseCase.execute(roleId))
                .expectNextMatches(role -> 
                    role.getName().equals("ADMIN") &&
                    role.isAdminRole()
                )
                .verifyComplete();
    }
}