package com.crediya.userservice.model.rol;

import com.crediya.userservice.model.user.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class RolTest {

    @Test
    void shouldCreateValidRolWhenAllDataIsCorrect() {
        // Test que el rol se construye correctamente con datos válidos
        assertThatCode(() -> Rol.builder()
                .id(1)
                .name("ADMIN")
                .description("Administrator role with full access")
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldCreateValidClienteRole() {
        assertThatCode(() -> Rol.builder()
                .id(2)
                .name("CLIENTE")
                .description("Client role")
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldFailWhenRoleNameIsNull() {
        // Test regla de dominio: nombre de rol requerido
        assertThatThrownBy(() -> Rol.builder()
                .id(1)
                .name(null)
                .description("Some description")
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Role name is required");
    }

    @Test
    void shouldFailWhenRoleNameIsEmpty() {
        // Test regla de dominio: nombre de rol no puede estar vacío
        assertThatThrownBy(() -> Rol.builder()
                .id(1)
                .name("   ")
                .description("Some description")
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Role name is required");
    }

    @Test
    void shouldFailWhenRoleIsNotAdminOrCliente() {
        // Test regla de dominio: solo se permiten ADMIN y CLIENTE
        assertThatThrownBy(() -> Rol.builder()
                .id(1)
                .name("MANAGER")
                .description("Manager role")
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Only ADMIN and CLIENTE roles are allowed");
    }

    @Test
    void shouldFailWhenDescriptionIsTooLong() {
        // Test regla de dominio: descripción muy larga
        String longDescription = "A".repeat(256);
        
        assertThatThrownBy(() -> Rol.builder()
                .id(1)
                .name("MANAGER")
                .description(longDescription)
                .build())
                .isInstanceOf(DomainValidationException.class)
                .hasMessage("Role description cannot exceed 255 characters");
    }

    @Test
    void shouldNormalizeRoleNameToUppercase() {
        // Test que el builder normaliza el nombre a mayúsculas
        Rol rol = Rol.builder()
                .id(1)
                .name("admin")  // minúsculas
                .description("Administrator role")
                .build();

        assertThat(rol.getName()).isEqualTo("ADMIN");
    }

    @Test
    void shouldIdentifyAdminRoleCorrectly() {
        Rol adminRole = Rol.builder()
                .name("ADMIN")
                .description("Administrator")
                .build();

        Rol clienteRole = Rol.builder()
                .name("CLIENTE")
                .description("Client")
                .build();

        assertThat(adminRole.isAdminRole()).isTrue();
        assertThat(clienteRole.isAdminRole()).isFalse();
    }

    @Test
    void shouldIdentifyClienteRoleCorrectly() {
        Rol clienteRole = Rol.builder()
                .name("CLIENTE")
                .description("Client")
                .build();

        Rol adminRole = Rol.builder()
                .name("ADMIN")
                .description("Administrator")
                .build();

        assertThat(clienteRole.isClienteRole()).isTrue();
        assertThat(adminRole.isClienteRole()).isFalse();
    }

    @Test
    void shouldDetermineUserManagementPermissions() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.canManageUsers()).isTrue();
        assertThat(clienteRole.canManageUsers()).isFalse();
    }

    @Test
    void shouldDetermineLoanApplicationPermissions() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.canViewAllLoanApplications()).isTrue();
        assertThat(adminRole.canApproveLoanApplications()).isTrue();
        assertThat(adminRole.canApplyForLoans()).isFalse();

        assertThat(clienteRole.canViewAllLoanApplications()).isFalse();
        assertThat(clienteRole.canApproveLoanApplications()).isFalse();
        assertThat(clienteRole.canApplyForLoans()).isTrue();
    }

    @Test
    void shouldReturnCorrectMinimumSalary() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.getMinimumSalaryForRole()).isEqualTo(2500000.0);
        assertThat(clienteRole.getMinimumSalaryForRole()).isEqualTo(1000000.0);
    }

    @Test
    void shouldAllowOnlyAdminAndClienteRoles() {
        // Test que solo ADMIN y CLIENTE son válidos
        String[] validRoles = {"ADMIN", "CLIENTE"};

        for (String roleName : validRoles) {
            assertThatCode(() -> Rol.builder()
                    .id(1)
                    .name(roleName)
                    .description("Valid loan system role")
                    .build())
                    .doesNotThrowAnyException();
        }
    }

    @Test
    void shouldAllowOptionalDescription() {
        // Test que la descripción es opcional
        assertThatCode(() -> Rol.builder()
                .id(1)
                .name("ADMIN")
                .description(null)
                .build())
                .doesNotThrowAnyException();
    }

    @Test
    void shouldCreateFromExistingWithoutValidation() {
        // Test que buildFromExisting no valida (para datos de BD)
        assertThatCode(() -> Rol.builder()
                .id(1)
                .name("invalid-name")  // Nombre inválido
                .description("A".repeat(300))  // Descripción muy larga
                .buildFromExisting())  // No debe validar
                .doesNotThrowAnyException();
    }

    @Test
    void shouldReturnCorrectSystemPermissionLevel() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.getSystemPermissionLevel()).isEqualTo("FULL_ACCESS");
        assertThat(clienteRole.getSystemPermissionLevel()).isEqualTo("LIMITED_ACCESS");
    }

    @Test
    void shouldIdentifyRegistrationPermissions() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.canRegisterUsers()).isTrue();
        assertThat(clienteRole.canRegisterUsers()).isFalse();
    }

    @Test
    void shouldIdentifyOwnLoanApplicationPermissions() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.canViewOwnLoanApplications()).isFalse();
        assertThat(clienteRole.canViewOwnLoanApplications()).isTrue();
    }

    @Test
    void shouldIdentifyRestrictedRoles() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.isRestrictedRole()).isFalse();
        assertThat(clienteRole.isRestrictedRole()).isTrue();
    }

    @Test
    void shouldIdentifyLoanEligibilityCheckRequirement() {
        Rol adminRole = Rol.builder().name("ADMIN").build();
        Rol clienteRole = Rol.builder().name("CLIENTE").build();

        assertThat(adminRole.requiresLoanEligibilityCheck()).isFalse();
        assertThat(clienteRole.requiresLoanEligibilityCheck()).isTrue();
    }

    @Test
    void shouldReturnZeroForUnknownRole() {
        // Para completar branch coverage en getMinimumSalaryForRole()
        // y getSystemPermissionLevel()
        // Simular rol desconocido usando buildFromExisting con nombre inválido
        Rol unknownRole = Rol.builder()
                .name("UNKNOWN") // Nombre inválido que no es ADMIN ni CLIENTE
                .description("Unknown role")
                .buildFromExisting(); // No valida, permite cualquier nombre
        
        assertThat(unknownRole.getMinimumSalaryForRole()).isEqualTo(0.0);
        assertThat(unknownRole.getSystemPermissionLevel()).isEqualTo("NO_ACCESS");
    }
}