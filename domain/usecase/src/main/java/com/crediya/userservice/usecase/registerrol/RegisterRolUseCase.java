package com.crediya.userservice.usecase.registerrol;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class RegisterRolUseCase {
    private final RolRepository rolRepository;
    private final LoggerPort logger;

    public Mono<Rol> execute(Rol rol) {
        // TODO: Implement when save functionality is needed
        return Mono.empty();
    }
}
