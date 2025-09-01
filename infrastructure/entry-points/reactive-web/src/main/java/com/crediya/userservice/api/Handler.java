package com.crediya.userservice.api;

import com.crediya.userservice.api.config.ValidationConfig;
import com.crediya.userservice.api.dto.CreateUserRequest;
import com.crediya.userservice.api.dto.DocumentoUserRequest;
import com.crediya.userservice.api.dto.EmailUserRequest;
import com.crediya.userservice.api.dto.UserValidationResponse;
import com.crediya.userservice.api.mapper.UserDTOMapper;
import com.crediya.userservice.model.user.exception.EntityNotFoundException;
import com.crediya.userservice.usecase.registeruser.ExistUserByDocumentUseCase;
import com.crediya.userservice.usecase.registeruser.GetUserByDocumentUseCase;
import com.crediya.userservice.usecase.registeruser.GetUserByEmailUseCase;
import com.crediya.userservice.usecase.registeruser.RegisterUserUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
@Slf4j
public class Handler {

    private final RegisterUserUseCase registerUserUseCase;
    private final GetUserByEmailUseCase getUserByEmailUseCase;
    private final GetUserByDocumentUseCase getUserByDocumentUseCase;
    private final ExistUserByDocumentUseCase existUserByDocumentUseCase;
    private final ValidationConfig validationConfig;
    private final UserDTOMapper userDTOMapper;

    @Operation(summary = "Crear un nuevo usuario", description = "Registra un nuevo usuario en el sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente",
                    content = @Content(schema = @Schema(implementation = com.crediya.userservice.api.dto.UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @ApiResponse(responseCode = "409", description = "Usuario ya existe")
    })
    public Mono<ServerResponse> createUser(ServerRequest request) {
        return request.bodyToMono(CreateUserRequest.class)
                .doOnNext(validationConfig::validate)
                .map(userDTOMapper::toCommand)
                .flatMap(registerUserUseCase::execute)
                .map(userDTOMapper::toResponse)
                .flatMap(user -> ServerResponse
                        .created(URI.create(request.uri().toString() + "/" + user.getId()))
                        .bodyValue(user));
    }

    @Operation(summary = "Obtener usuario por email", description = "Busca un usuario por su dirección de email")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(schema = @Schema(implementation = com.crediya.userservice.api.dto.UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Email inválido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public Mono<ServerResponse> getUserByEmail(ServerRequest request) {

        return Mono.justOrEmpty(request.queryParam("email"))
                .map(email -> {
                    EmailUserRequest emailDTO = new EmailUserRequest();
                    emailDTO.setEmail(email);
                    return emailDTO;
                })
                //.doOnNext(this::validate)
                .doOnNext(validationConfig::validate)
                .flatMap(e -> getUserByEmailUseCase.execute(e.getEmail()))
                //.map(UserMapper::toResponse)
                .map(userDTOMapper::toResponse)
                .flatMap(user -> ServerResponse.ok().bodyValue(user));
    }

    @Operation(summary = "Obtener usuario por documento", description = "Busca un usuario por su número de documento")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Usuario encontrado",
                    content = @Content(schema = @Schema(implementation = com.crediya.userservice.api.dto.UserResponse.class))),
            @ApiResponse(responseCode = "400", description = "Documento inválido"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public Mono<ServerResponse> getUserByDocument(ServerRequest request) {
        return Mono.justOrEmpty(request.queryParam("documento"))
                .map(d -> {
                    DocumentoUserRequest documentoDTO = new DocumentoUserRequest();
                    documentoDTO.setDocumento(d);
                    return documentoDTO;
                })
                //.doOnNext(this::validate)
                .doOnNext(validationConfig::validate)
                .flatMap(d -> getUserByDocumentUseCase.execute(d.getDocumento()))
                //.map(UserMapper::toResponse)
                .map(userDTOMapper::toResponse)
                .flatMap(user -> ServerResponse.ok().bodyValue(user));
    }

    @Operation(summary = "Validar existencia de usuario", description = "Verifica si existe un usuario activo con el documento especificado")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Validación completada",
                    content = @Content(schema = @Schema(implementation = com.crediya.userservice.api.dto.UserValidationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Documento inválido")
    })
    public Mono<ServerResponse> validateUser(ServerRequest request) {
        String documento = request.pathVariable("documento");

        DocumentoUserRequest documentoDTO = new DocumentoUserRequest();
        documentoDTO.setDocumento(documento);
        return Mono.just(documentoDTO)
                .doOnNext(validationConfig::validate)
                .flatMap(e -> existUserByDocumentUseCase.execute(e.getDocumento())
                        .switchIfEmpty(Mono.error(EntityNotFoundException.userNotFoundByDocument(e.getDocumento())))
                        .flatMap(isValid -> buildSuccessResponse(e.getDocumento(), isValid))
                        .doOnSuccess(response -> log.info("Response sent for document: {}", e.getDocumento()))
                );
    }

    private Mono<ServerResponse> buildSuccessResponse(String documento, Boolean isValid) {
        UserValidationResponse response = UserValidationResponse.builder()
                .documento(documento)
                .active(isValid)
                .status(isValid ? "ACTIVE" : "INACTIVE")
                .message(isValid ? "Active and valid user" : "Inactive user")
                .validatedAt(LocalDateTime.now())
                .build();

        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(response);
    }

}
