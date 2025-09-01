package com.crediya.userservice.model.rol;

import com.crediya.userservice.model.user.exception.DomainValidationException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Rol {

    private Integer id;
    private String name;
    private String description;
    
    // Reglas de dominio para Rol (solo ADMIN y CLIENTE)
    public void validateBusinessRules() {
        validateRoleName();
        validateRoleDescription();
        validateOnlyValidRoles();
    }
    
    private void validateRoleName() {
        if (name == null || name.trim().isEmpty()) {
            throw new DomainValidationException("Role name is required");
        }
    }
    
    private void validateRoleDescription() {
        if (description != null && description.length() > 255) {
            throw new DomainValidationException("Role description cannot exceed 255 characters");
        }
    }
    
    private void validateOnlyValidRoles() {
        // Regla de negocio: solo se permiten ADMIN y CLIENTE
        if (!isAdminRole() && !isClienteRole()) {
            throw new DomainValidationException("Only ADMIN and CLIENTE roles are allowed");
        }
    }
    
    // Métodos de comportamiento del dominio específicos
    public boolean isAdminRole() {
        return "ADMIN".equalsIgnoreCase(name);
    }
    
    public boolean isClienteRole() {
        return "CLIENTE".equalsIgnoreCase(name);
    }
    
    // Permisos específicos para el dominio de préstamos
    public boolean canManageUsers() {
        return isAdminRole();
    }
    
    public boolean canRegisterUsers() {
        return isAdminRole(); // Solo admin puede registrar usuarios en el sistema de préstamos
    }
    
    public boolean canViewAllLoanApplications() {
        return isAdminRole(); // Solo admin puede ver todas las solicitudes de préstamo
    }
    
    public boolean canApproveLoanApplications() {
        return isAdminRole(); // Solo admin puede aprobar préstamos
    }
    
    public boolean canApplyForLoans() {
        return isClienteRole(); // Solo clientes pueden solicitar préstamos
    }
    
    public boolean canViewOwnLoanApplications() {
        return isClienteRole(); // Clientes pueden ver sus propias solicitudes
    }
    
    public boolean isRestrictedRole() {
        return isClienteRole(); // Cliente tiene acceso restringido
    }
    
    public boolean requiresLoanEligibilityCheck() {
        return isClienteRole(); // Clientes necesitan verificación de elegibilidad
    }
    
    public double getMinimumSalaryForRole() {
        // Salario mínimo mensual requerido por rol para acceder al sistema
        if (isAdminRole()) return 2500000.0; // Admin mínimo 2.5M mensual
        if (isClienteRole()) return 1000000.0; // Cliente mínimo 1M mensual para elegibilidad básica
        return 0.0;
    }
    
    public String getSystemPermissionLevel() {
        // Nivel de permisos en el sistema de usuarios
        if (isAdminRole()) return "FULL_ACCESS";
        if (isClienteRole()) return "LIMITED_ACCESS";
        return "NO_ACCESS";
    }
    
    // Builder Pattern con validación automática
    public static RolBuilder builder() {
        return new RolBuilder();
    }
    
    public static class RolBuilder {
        private Integer id;
        private String name;
        private String description;
        
        private RolBuilder() {}
        
        public RolBuilder id(Integer id) {
            this.id = id;
            return this;
        }
        
        public RolBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public RolBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public Rol build() {
            Rol rol = new Rol();
            rol.id = this.id;
            rol.name = this.name != null ? this.name.toUpperCase().trim() : null; // Normalizar nombre
            rol.description = this.description;
            
            // Validación automática para nuevos roles
            rol.validateBusinessRules();
            
            return rol;
        }
        
        // Método para crear desde datos existentes (sin validación)
        public Rol buildFromExisting() {
            Rol rol = new Rol();
            rol.id = this.id;
            rol.name = this.name;
            rol.description = this.description;
            
            return rol;
        }
    }
}
