package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.LoggerContext;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;


@AllArgsConstructor
public class GetUserByEmailUseCase {
    private final UserRepository userRepository;
    private final LoggerPort logger;
    public Mono<User> execute(String email) {
        LoggerContext context = LoggerContext.forUser(email,"OBTENER_USER");
        logger.info("Iniciando Obtener usuario por Email", context);
        return Mono.fromCallable(() -> new Email(email)) // Valida formato
                .flatMap(emailVO -> userRepository.getUser(emailVO.getValue())
                        .switchIfEmpty(Mono.error(EntityNotFoundException.userNotFoundByEmail(email)))
                        .doOnSuccess(user -> logger.info("Usuario encontrado con email: "+user.getEmail().getValue(), context))
                        .doOnError(error -> logger.error("Error al obtener user con email: "+email, error.getCause(),context)));
    }


}
