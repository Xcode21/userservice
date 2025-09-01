package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.LoggerContext;
import lombok.AllArgsConstructor;
import reactor.core.publisher.Mono;

@AllArgsConstructor
public class ExistUserByDocumentUseCase {
    private final UserRepository userRepository;
    private final LoggerPort logger;

    public Mono<Boolean> execute(String documento) {
        String docTrim = documento.trim();
        LoggerContext context = LoggerContext.forUser(docTrim, "VALIDAR_USER");
        logger.info("Iniciando validación de usuario desde microservicio externo", context);

        return checkUserExistence(docTrim, context)
                .doOnSuccess(v -> logger.info("Usuario validado exitosamente", context))
                .doOnError(error -> logger.error("Error en validación de usuario", error, context));
    }



    private Mono<Boolean> checkUserExistence(String documento, LoggerContext context) {
        logger.info("Validando documento de usuario", context);
        return userRepository.existDocumento(documento)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(EntityNotFoundException.userNotFoundByDocument(documento));
                    }
                    return Mono.just(true);
                });
    }

}
