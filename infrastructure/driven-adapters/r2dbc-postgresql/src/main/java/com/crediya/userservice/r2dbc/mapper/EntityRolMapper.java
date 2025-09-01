package com.crediya.userservice.r2dbc.mapper;

import com.crediya.userservice.model.rol.Rol;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface EntityRolMapper {
    
    @Named("integerToRol")
    default Rol integerToRol(Integer rolId) {
        return rolId != null ? Rol.builder().id(rolId).buildFromExisting() : null;
    }

    @Named("rolToInteger") 
    default Integer rolToInteger(Rol rol) {
        return rol != null ? rol.getId() : null;
    }

    @Named("stringToRolWithName")
    default Rol stringToRolWithName(String rolName) {
        return rolName != null ? Rol.builder().name(rolName).buildFromExisting() : null;
    }
}