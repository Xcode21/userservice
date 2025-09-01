package com.crediya.userservice.r2dbc;

import com.crediya.userservice.r2dbc.dto.UserProjection;
import com.crediya.userservice.r2dbc.entity.UserEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.ReactiveQueryByExampleExecutor;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;


public interface UserRepository extends ReactiveCrudRepository<UserEntity, UUID>, ReactiveQueryByExampleExecutor<UserEntity> {

    @Query("SELECT * FROM users WHERE email = :email")
    Mono<UserEntity> findByEmail(String email);
    Mono<UserEntity> findByDocument(String document);
    Mono<Boolean> existsByEmail(String email);
    Mono<Boolean> existsByDocument(String document);
    @Query("SELECT u.id, u.nombres, u.apellidos, u.fecha_nacimiento, u.direccion, " +
            "u.telefono, u.email, u.documento, u.salario_base, u.fecha_creacion, r.nombre as rol_nombre " +
            "FROM users u INNER JOIN rol r ON u.id_rol = r.id " +
            "WHERE u.id = :id")
    Mono<UserProjection> userWithRole(UUID id);

}
