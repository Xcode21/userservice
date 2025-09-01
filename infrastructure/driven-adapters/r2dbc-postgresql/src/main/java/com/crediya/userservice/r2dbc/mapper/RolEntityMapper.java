package com.crediya.userservice.r2dbc.mapper;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.r2dbc.entity.RolEntity;

public class RolEntityMapper {

    public static Rol toDomain(RolEntity entity) {
        if (entity == null) {
            return null;
        }

        return Rol.builder()
                .id(entity.getId())
                .name(entity.getNombre())
                .description(entity.getDescripcion())
                .build();
    }

    public static RolEntity toEntity(Rol domain) {
        if (domain == null) {
            return null;
        }

        return RolEntity.builder()
                .id(domain.getId())
                .nombre(domain.getName())
                .descripcion(domain.getDescription())
                .build();
    }
}
