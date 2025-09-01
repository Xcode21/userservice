package com.crediya.userservice.r2dbc.mapper;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.r2dbc.dto.UserProjection;
import com.crediya.userservice.r2dbc.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        uses = {EntityEmailMapper.class, EntitySalaryMapper.class, EntityRolMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserEntityMapper {

    default User toDomain(UserEntity entity) {
        if (entity == null) return null;
        
        return User.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .birthDate(entity.getBirthDate())
                .address(entity.getAddress())
                .phone(entity.getPhone())
                .email(entity.getEmail() != null ? new com.crediya.userservice.model.user.vo.Email(entity.getEmail()) : null)
                .documento(entity.getDocument())
                .baseSalary(entity.getBaseSalary() != null ? new com.crediya.userservice.model.user.vo.Salary(entity.getBaseSalary()) : null)
                .rol(entity.getRol() != null ? com.crediya.userservice.model.rol.Rol.builder().id(entity.getRol()).buildFromExisting() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .buildFromExisting();
    }

    default User toDomainProjection(UserProjection projection) {
        if (projection == null) return null;
        
        return User.builder()
                .id(projection.id())
                .firstName(projection.nombres())
                .lastName(projection.apellidos())
                .birthDate(projection.fechaNacimiento())
                .address(projection.direccion())
                .phone(projection.telefono())
                .email(projection.email() != null ? new com.crediya.userservice.model.user.vo.Email(projection.email()) : null)
                .documento(projection.documento())
                .baseSalary(projection.salarioBase() != null ? new com.crediya.userservice.model.user.vo.Salary(projection.salarioBase()) : null)
                .rol(projection.rolNombre() != null ? com.crediya.userservice.model.rol.Rol.builder().name(projection.rolNombre()).buildFromExisting() : null)
                .createdAt(projection.fechaCreacion())
                .updatedAt(null)
                .buildFromExisting();
    }

    @Mapping(target = "id", source = "id") // Para nuevos users será null
    @Mapping(target = "email", source = "email", qualifiedByName = "emailToString")
    @Mapping(target = "baseSalary", source = "baseSalary", qualifiedByName = "salaryToBigDecimal")
    @Mapping(target = "document", source = "documento")
    @Mapping(target = "rol", source = "rol", qualifiedByName = "rolToInteger")
    UserEntity toEntity(User domain);
}
