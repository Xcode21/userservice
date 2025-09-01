package com.crediya.userservice.r2dbc;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.Salary;
import com.crediya.userservice.r2dbc.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MyReactiveRepositoryAdapter Tests")
class UserRepositoryAdapterTest {

    @Mock
    private UserRepository repository;

    @Mock
    private ObjectMapper mapper;

    @InjectMocks
    private UserRepositoryAdapter repositoryAdapter;

    private User domainUser;
    private UserEntity userEntity;
    private final String testEmail = "test@example.com";
    private final String testDocument = "12345678";

    @BeforeEach
    void setUp() {
        UUID userId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        domainUser = User.builder()
                .id(userId)
                .firstName("Juan")
                .lastName("Pérez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Calle 123 #45-67")
                .phone("3001234567")
                .email(new Email(testEmail))
                .documento(testDocument)
                .baseSalary(new Salary(new BigDecimal("5000000")))
                .createdAt(now)
                .updatedAt(now)
                .build();

        userEntity = UserEntity.builder()
                .id(userId)
                .firstName("Juan")
                .lastName("Pérez")
                .birthDate(LocalDate.of(1990, 5, 15))
                .address("Calle 123 #45-67")
                .phone("3001234567")
                .email(testEmail)
                .document(testDocument)
                .baseSalary(new BigDecimal("5000000"))
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    @Test
    @DisplayName("Debe guardar usuario exitosamente")
    void shouldSaveUserSuccessfully() {
        // Given
        when(repository.save(any(UserEntity.class))).thenReturn(Mono.just(userEntity));

        // When & Then
        StepVerifier.create(repositoryAdapter.saveUser(domainUser))
                .expectNextMatches(savedUser -> {
                    assert savedUser.getId().equals(domainUser.getId());
                    assert savedUser.getFirstName().equals("Juan");
                    assert savedUser.getLastName().equals("Pérez");
                    assert savedUser.getEmail().getValue().equals(testEmail);
                    assert savedUser.getDocumento().equals(testDocument);
                    assert savedUser.getBaseSalary().getValue().equals(new BigDecimal("5000000"));
                    return true;
                })
                .verifyComplete();

        verify(repository).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("Debe verificar si existe email correctamente - existe")
    void shouldCheckEmailExistsCorrectly_WhenExists() {
        // Given
        when(repository.existsByEmail(testEmail)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(repositoryAdapter.existEmail(testEmail))
                .expectNext(true)
                .verifyComplete();

        verify(repository).existsByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe verificar si existe email correctamente - no existe")
    void shouldCheckEmailExistsCorrectly_WhenNotExists() {
        // Given
        when(repository.existsByEmail(testEmail)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(repositoryAdapter.existEmail(testEmail))
                .expectNext(false)
                .verifyComplete();

        verify(repository).existsByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe verificar si existe documento correctamente - existe")
    void shouldCheckDocumentExistsCorrectly_WhenExists() {
        // Given
        when(repository.existsByDocument(testDocument)).thenReturn(Mono.just(true));

        // When & Then
        StepVerifier.create(repositoryAdapter.existDocumento(testDocument))
                .expectNext(true)
                .verifyComplete();

        verify(repository).existsByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe verificar si existe documento correctamente - no existe")
    void shouldCheckDocumentExistsCorrectly_WhenNotExists() {
        // Given
        when(repository.existsByDocument(testDocument)).thenReturn(Mono.just(false));

        // When & Then
        StepVerifier.create(repositoryAdapter.existDocumento(testDocument))
                .expectNext(false)
                .verifyComplete();

        verify(repository).existsByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe obtener usuario por email exitosamente")
    void shouldGetUserByEmailSuccessfully() {
        // Given
        when(repository.findByEmail(testEmail)).thenReturn(Mono.just(userEntity));

        // When & Then
        StepVerifier.create(repositoryAdapter.getUser(testEmail))
                .expectNextMatches(foundUser -> {
                    assert foundUser.getId().equals(domainUser.getId());
                    assert foundUser.getFirstName().equals("Juan");
                    assert foundUser.getLastName().equals("Pérez");
                    assert foundUser.getEmail().getValue().equals(testEmail);
                    assert foundUser.getDocumento().equals(testDocument);
                    return true;
                })
                .verifyComplete();

        verify(repository).findByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe retornar vacío cuando no encuentra usuario por email")
    void shouldReturnEmptyWhenUserNotFoundByEmail() {
        // Given
        when(repository.findByEmail(testEmail)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(repositoryAdapter.getUser(testEmail))
                .verifyComplete();

        verify(repository).findByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe obtener usuario por documento exitosamente")
    void shouldGetUserByDocumentSuccessfully() {
        // Given
        when(repository.findByDocument(testDocument)).thenReturn(Mono.just(userEntity));

        // When & Then
        StepVerifier.create(repositoryAdapter.getUserByDocument(testDocument))
                .expectNextMatches(foundUser -> {
                    assert foundUser.getId().equals(domainUser.getId());
                    assert foundUser.getFirstName().equals("Juan");
                    assert foundUser.getLastName().equals("Pérez");
                    assert foundUser.getEmail().getValue().equals(testEmail);
                    assert foundUser.getDocumento().equals(testDocument);
                    return true;
                })
                .verifyComplete();

        verify(repository).findByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe retornar vacío cuando no encuentra usuario por documento")
    void shouldReturnEmptyWhenUserNotFoundByDocument() {
        // Given
        when(repository.findByDocument(testDocument)).thenReturn(Mono.empty());

        // When & Then
        StepVerifier.create(repositoryAdapter.getUserByDocument(testDocument))
                .verifyComplete();

        verify(repository).findByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe manejar error del repositorio al guardar")
    void shouldHandleRepositoryErrorWhenSaving() {
        // Given
        RuntimeException repositoryError = new RuntimeException("Database connection failed");
        when(repository.save(any(UserEntity.class))).thenReturn(Mono.error(repositoryError));

        // When & Then
        StepVerifier.create(repositoryAdapter.saveUser(domainUser))
                .expectError(RuntimeException.class)
                .verify();

        verify(repository).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("Debe manejar error del repositorio al verificar email")
    void shouldHandleRepositoryErrorWhenCheckingEmail() {
        // Given
        RuntimeException repositoryError = new RuntimeException("Database connection failed");
        when(repository.existsByEmail(testEmail)).thenReturn(Mono.error(repositoryError));

        // When & Then
        StepVerifier.create(repositoryAdapter.existEmail(testEmail))
                .expectError(RuntimeException.class)
                .verify();

        verify(repository).existsByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe manejar error del repositorio al verificar documento")
    void shouldHandleRepositoryErrorWhenCheckingDocument() {
        // Given
        RuntimeException repositoryError = new RuntimeException("Database connection failed");
        when(repository.existsByDocument(testDocument)).thenReturn(Mono.error(repositoryError));

        // When & Then
        StepVerifier.create(repositoryAdapter.existDocumento(testDocument))
                .expectError(RuntimeException.class)
                .verify();

        verify(repository).existsByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe manejar error del repositorio al buscar por email")
    void shouldHandleRepositoryErrorWhenFindingByEmail() {
        // Given
        RuntimeException repositoryError = new RuntimeException("Database connection failed");
        when(repository.findByEmail(testEmail)).thenReturn(Mono.error(repositoryError));

        // When & Then
        StepVerifier.create(repositoryAdapter.getUser(testEmail))
                .expectError(RuntimeException.class)
                .verify();

        verify(repository).findByEmail(testEmail);
    }

    @Test
    @DisplayName("Debe manejar error del repositorio al buscar por documento")
    void shouldHandleRepositoryErrorWhenFindingByDocument() {
        // Given
        RuntimeException repositoryError = new RuntimeException("Database connection failed");
        when(repository.findByDocument(testDocument)).thenReturn(Mono.error(repositoryError));

        // When & Then
        StepVerifier.create(repositoryAdapter.getUserByDocument(testDocument))
                .expectError(RuntimeException.class)
                .verify();

        verify(repository).findByDocument(testDocument);
    }

    @Test
    @DisplayName("Debe mapear correctamente entre dominio y entidad al guardar")
    void shouldMapCorrectlyBetweenDomainAndEntityWhenSaving() {
        // Given
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);

            // Verificar que el mapeo de dominio a entidad sea correcto
            assert entity.getFirstName().equals(domainUser.getFirstName());
            assert entity.getLastName().equals(domainUser.getLastName());
            assert entity.getEmail().equals(domainUser.getEmail().getValue());
            assert entity.getDocument().equals(domainUser.getDocumento());
            assert entity.getBaseSalary().equals(domainUser.getBaseSalary().getValue());

            return Mono.just(userEntity);
        });

        // When & Then
        StepVerifier.create(repositoryAdapter.saveUser(domainUser))
                .expectNextMatches(savedUser -> {
                    // Verificar que el mapeo de entidad a dominio sea correcto
                    assert savedUser.getFirstName().equals(userEntity.getFirstName());
                    assert savedUser.getLastName().equals(userEntity.getLastName());
                    assert savedUser.getEmail().getValue().equals(userEntity.getEmail());
                    assert savedUser.getDocumento().equals(userEntity.getDocument());
                    assert savedUser.getBaseSalary().getValue().equals(userEntity.getBaseSalary());
                    return true;
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("Debe manejar usuario nulo correctamente")
    void shouldHandleNullUserCorrectly() {
        // Given
        User nullUser = null;

        StepVerifier.create(repositoryAdapter.saveUser(nullUser))
                .expectError(NullPointerException.class)
                .verify();
    }
}