package com.crediya.userservice.usecase.registerrol;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.vo.LoggerContext;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class GetRolByIdUseCase {
    private final RolRepository rolRepository;
    private final LoggerPort logger;

    public Mono<Rol> execute(Integer idRol) {
        LoggerContext context = LoggerContext.forUser("Rol: "+idRol, "OBTENER_ROL_ID");
        logger.info("Iniciando Obtener usuario por Id", context);
        return rolRepository.getRolById(idRol)
                .switchIfEmpty(Mono.error(new DomainValidationException("Rol no encontrado")))
                .doOnSuccess(rol -> logger.info("Rol: "+rol.getName(), context))
                .doOnError(error -> logger.error("Error al obtener rol con id: " + idRol, error.getCause(), context));
    }
}
