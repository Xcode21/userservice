package com.crediya.userservice.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class RouterRest {

    @Bean
    public WebProperties.Resources resources() {
        return new WebProperties.Resources();
    }

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/users",
                    method = RequestMethod.POST,
                    beanClass = Handler.class,
                    beanMethod = "createUser",
                    operation = @Operation(
                            operationId = "createUser",
                            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = com.crediya.userservice.api.dto.CreateUserRequest.class)
                                    )
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Usuario creado")
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users/by-email",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "getUserByEmail",
                    operation = @Operation(
                            operationId = "getUserByEmail",
                            parameters = {
                                    @Parameter(name = "email", description = "Email del usuario", required = true, in = ParameterIn.QUERY)
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users/by-document",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "getUserByDocument",
                    operation = @Operation(
                            operationId = "getUserByDocument",
                            parameters = {
                                    @Parameter(name = "documento", description = "Documento del usuario", required = true, in = ParameterIn.QUERY)
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/users/by-document/{documento}",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "validateUser",
                    operation = @Operation(
                            operationId = "validateUser",
                            parameters = {
                                    @Parameter(name = "documento", description = "Documento del usuario a validar", required = true, in = ParameterIn.PATH)
                            }
                    )
            )
    })
    public RouterFunction<ServerResponse> userRoutes(Handler handler) {
        return RouterFunctions.route()
                .path("/api/users", builder -> builder
                        .GET("/by-email", handler::getUserByEmail)
                        .GET("/by-document", handler::getUserByDocument)
                        .POST("", handler::createUser)
                        .GET("/by-document/{documento}", handler::validateUser)
                )
                .build();
    }


}
