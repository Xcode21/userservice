package com.crediya.userservice.usecase.registeruser;

import com.crediya.userservice.model.rol.gateways.RolRepository;
import com.crediya.userservice.model.user.User;
import com.crediya.userservice.model.user.exception.BusinessRuleException;
import com.crediya.userservice.model.user.exception.DomainException;
import com.crediya.userservice.model.user.exception.DomainValidationException;
import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.gateways.TransactionPort;
import com.crediya.userservice.model.user.gateways.UserRepository;
import com.crediya.userservice.model.user.vo.Email;
import com.crediya.userservice.model.user.vo.LoggerContext;
import com.crediya.userservice.model.user.vo.Salary;
import com.crediya.userservice.usecase.registeruser.command.RegisterUserCommand;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;


@RequiredArgsConstructor
public class RegisterUserUseCase {
    private final UserRepository userRepository;
    private final RolRepository rolRepository;
    private final LoggerPort logger;
    private final TransactionPort transactionPort;


    public Mono<User> execute(RegisterUserCommand command) {
        LoggerContext context = LoggerContext.forUser(command.getDocumento(), "CREATE_USER");
        logger.info("Iniciando creación de usuario", context);
        
        /*Mono<User> userCreationOperation = */
        return  validarCorreoUnico(command)
                .flatMap(this::validarDocumentoUnico)
                .flatMap(cmd -> rolRepository.getRolById(cmd.getRol())
                        .switchIfEmpty(Mono.error(new DomainValidationException("Rol no encontrado")))
                        .map(rol -> User.builder()
                                .firstName(cmd.getFirstName())
                                .lastName(cmd.getLastName())
                                .birthDate(cmd.getBirthDate())
                                .address(cmd.getAddress())
                                .phone(cmd.getPhone())
                                .email(new Email(cmd.getEmail()))
                                .documento(cmd.getDocumento())
                                .baseSalary(new Salary(cmd.getBaseSalary()))
                                .rol(rol)
                                .build()))
                .flatMap(userRepository::saveUser)
                .flatMap(u -> userRepository.getUserWithRole(u.getId()))

                 /*return transactionPort.withTransaction(userCreationOperation)*/
                .doOnSuccess(e -> logger.info("User registrado", context))
                .doOnError(DomainValidationException.class, error ->
                        logger.info("Error validation: " + error.getMessage(), context))
                .doOnError(BusinessRuleException.class, error ->
                        logger.info("Business rule violation: " + error.getMessage(), context))
                .doOnError(error -> !(error instanceof DomainException), error ->
                        logger.error("Unexpected error: " + error.getMessage(), error, context));
    }


    private Mono<RegisterUserCommand> validarCorreoUnico(RegisterUserCommand command) {
        String em = command.getEmail();
        return userRepository.existEmail(em)
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(BusinessRuleException.emailAlreadyExists(command.getEmail())))
                .thenReturn(command);
    }

    private Mono<RegisterUserCommand> validarDocumentoUnico(RegisterUserCommand command) {
        return userRepository.existDocumento(command.getDocumento())
                .filter(exists -> !exists)
                .switchIfEmpty(Mono.error(BusinessRuleException.documentAlreadyExists(command.getDocumento())))
                .thenReturn(command);
    }

}
