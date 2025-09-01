package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.LoggerContext;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class GetUserByDocumentUseCase {
    private final UserRepository userRepository;
    private final LoggerPort logger;

    public Mono<User> execute(String documento) {
        LoggerContext context = LoggerContext.forUser(documento, "OBTENER_USER_DOCUMENTO");
        logger.info("Iniciando Obtener usuario por Documento", context);
        return Mono.just(documento)
                .flatMap(userRepository::getUserByDocument)
                .switchIfEmpty(Mono.error(EntityNotFoundException.userNotFoundByDocument(documento)))
                .doOnSuccess(user -> logger.info("Usuario encontrado con email: " + user.getDocumento(), context))
                .doOnError(error -> logger.error("Error al obtener user con email: " + documento, error.getCause(), context));
    }

}
