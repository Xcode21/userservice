package com.crediya.userservice.service;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.usecase.registeruser.command.RegisterUserCommand;
import com.crediya.userservice.usecase.registeruser.RegisterUserUseCase;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Service
@AllArgsConstructor
public class UserApplicationService {
    private final RegisterUserUseCase registerUserUseCase;
    private final TransactionalOperator transactionalOperator;

    public Mono<User> registerUser(RegisterUserCommand user) {
        return registerUserUseCase.execute(user)
                .as(transactionalOperator::transactional) // Transacción aquí
                .doOnError(error ->
                        System.err.println("Error en aplicación al registrar user: " + error.getMessage())
                );
    }
}
