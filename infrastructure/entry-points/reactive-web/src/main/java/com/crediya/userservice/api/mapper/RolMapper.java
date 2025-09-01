package com.crediya.userservice.api.mapper;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.user.exception.ValidationException;
import org.mapstruct.Mapper;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface RolMapper {

    @Named("integerToRol")
    default Rol integerToRol(Integer idrol) {
        try {/*
            return idrol != null ? new Rol().toBuilder().id(idrol).build() : null;*/
            return idrol != null ? Rol
                    .builder()
                    .id(idrol)
                    .buildFromExisting() : null;
        } catch (IllegalArgumentException e) {
            throw ValidationException.invalidUserData("Rol inválido: " + idrol);
        }
    }

    @Named("rolToString")
    default String RolToString(Rol rol) {
        try {
            return rol != null ? rol.getName() : null;
        } catch (IllegalArgumentException e) {
            throw ValidationException.invalidUserData("Rol inválido ");
        }
    }


}
