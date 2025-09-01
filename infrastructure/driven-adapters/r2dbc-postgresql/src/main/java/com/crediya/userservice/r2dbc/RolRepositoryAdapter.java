package com.crediya.userservice.r2dbc;

import com.crediya.userservice.model.rol.Rol;
import com.crediya.userservice.r2dbc.entity.RolEntity;
import com.crediya.userservice.r2dbc.helper.ReactiveAdapterOperations;
import com.crediya.userservice.r2dbc.mapper.RolEntityMapper;
import io.r2dbc.spi.R2dbcException;
import lombok.extern.log4j.Log4j2;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@Log4j2
public class RolRepositoryAdapter extends ReactiveAdapterOperations<
        Rol,
        RolEntity,
        Integer,
        RolRepository
        > implements com.crediya.userservice.model.rol.gateways.RolRepository {

    public RolRepositoryAdapter(RolRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Rol.class));
    }


    @Override
    public Mono<Rol> getRolById(Integer id) {
        return repository.findRolById(id)
                .map(RolEntityMapper::toDomain)
                .onErrorMap(R2dbcException.class, ex ->
                        new RuntimeException("Database connection error finding user by email", ex));
    }
}
