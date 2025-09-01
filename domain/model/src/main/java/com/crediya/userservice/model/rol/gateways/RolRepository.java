package com.crediya.userservice.model.rol.gateways;

import com.crediya.userservice.model.rol.Rol;
import reactor.core.publisher.Mono;

public interface RolRepository {

    Mono<Rol> getRolById(Integer id);


}
