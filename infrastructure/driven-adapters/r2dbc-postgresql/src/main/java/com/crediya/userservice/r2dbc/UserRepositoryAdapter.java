package com.crediya.userservice.r2dbc;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.r2dbc.entity.UserEntity;
import com.crediya.userservice.r2dbc.helper.ReactiveAdapterOperations;
import com.crediya.userservice.r2dbc.mapper.UserEntityMapper;
import io.r2dbc.spi.R2dbcException;
import lombok.extern.log4j.Log4j2;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.concurrent.TimeoutException;

@Repository
@Log4j2
@Transactional
public class UserRepositoryAdapter extends ReactiveAdapterOperations<
        User,
        UserEntity,
        UUID,
        UserRepository
        > implements com.crediya.userservice.model.user.gateways.UserRepository {

    private final UserEntityMapper userEntityMapper;

    public UserRepositoryAdapter(UserRepository repository, ObjectMapper mapper, UserEntityMapper userEntityMapper) {
        super(repository, mapper, d -> mapper.map(d, User.class));
        this.userEntityMapper = userEntityMapper;
    }

    @Override
    public Mono<User> saveUser(User user) {
        return repository.save(userEntityMapper.toEntity(user))
                .map(userEntityMapper::toDomain)
                .doOnSuccess(u -> log.info("User saved with email: {}", u.getEmail()))
                .doOnError(ex -> log.error("Error saving user with email: {}", user.getEmail(), ex))
                .onErrorMap(R2dbcException.class, ex -> 
                    new RuntimeException("Database connection error: " + ex.getMessage(), ex))
                .onErrorMap(TimeoutException.class, ex -> 
                    new RuntimeException("Database timeout while saving user", ex));
    }

    @Override
    public Mono<Boolean> existEmail(String email) {
        return repository.existsByEmail(email)
                .map(Boolean::valueOf)
                .onErrorMap(R2dbcException.class, ex -> 
                    new RuntimeException("Database connection error checking email", ex));
    }

    @Override
    public Mono<Boolean> existDocumento(String document) {
        return repository.existsByDocument(document)
                .onErrorMap(R2dbcException.class, ex -> 
                    new RuntimeException("Database connection error checking document", ex));
    }

    @Override
    public Mono<User> getUser(String email) {
        return repository.findByEmail(email)
                .map(userEntityMapper::toDomain)
                .onErrorMap(R2dbcException.class, ex -> 
                    new RuntimeException("Database connection error finding user by email", ex));
    }

    @Override
    public Mono<User> getUserByDocument(String document) {
        return repository.findByDocument(document)
                .map(userEntityMapper::toDomain)
                .onErrorMap(R2dbcException.class, ex -> 
                    new RuntimeException("Database connection error finding user by document", ex));
    }

    @Override
    public Mono<User> getUserWithRole(UUID idUser) {
        return repository.userWithRole(idUser)
                .switchIfEmpty(Mono.error(new DomainValidationException("No user found with id " + idUser.toString())))
                .map(userEntityMapper::toDomainProjection)
                .onErrorMap(R2dbcException.class, ex ->
                        new RuntimeException("Database connection error finding user by id", ex));
    }
}
