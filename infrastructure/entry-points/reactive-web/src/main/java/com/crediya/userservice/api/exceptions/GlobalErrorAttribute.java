package com.crediya.userservice.api.exceptions;

import com.crediya.userservice.model.user.exception.*;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.reactive.error.DefaultErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class GlobalErrorAttribute extends DefaultErrorAttributes {

    @Override
    public Map<String, Object> getErrorAttributes(ServerRequest request, ErrorAttributeOptions options) {

        Map<String, Object> errorMap = new HashMap<>();
        Throwable error = this.getError(request);
        CustomErrorResponse errorInfo = determineErrorInfo(error);
        putMessageLog(error, errorInfo, request);
        errorMap.put("message", error.getMessage());
        errorMap.put("endpoint url ", request.path());
        errorMap.put("status", errorInfo.getStatusCode());
        
        // Add error code if it's a domain exception
        if (error instanceof DomainException domainException) {
            errorMap.put("errorCode", domainException.getErrorCodeValue());
        }
        return errorMap;
    }

    private void putMessageLog(Throwable error, CustomErrorResponse errorInfo, ServerRequest request) {
        String method = request.method().name();
        String path = request.path();
        switch (errorInfo.getLogLevel()) {
            case "info" -> {
                log.info("Client request: {} {} → {} ({})",
                        method, path, errorInfo.getStatusCode(), error.getMessage());
            }
            case "warn" -> {
                log.warn("Client error: {} {} → {} - {}",
                        method, path, errorInfo.getStatusCode(), error.getMessage());
            }
            case "error" -> {
                log.error("Server error: {} {} → {} - [{}]",
                        method, path, errorInfo.getStatusCode(), error.getMessage(), error);
            }
        }

    }

    private CustomErrorResponse determineErrorInfo(Throwable error) {

        if (error instanceof ConstraintViolationException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .errorCode(DomainErrorCode.INVALID_EMAIL_FORMAT.getCode())
                    .statusCode(HttpStatus.UNPROCESSABLE_ENTITY.value())
                    .logLevel("warn")
                    .build();
        }

        // Handle domain exceptions with improved categorization
        if (error instanceof ValidationException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .logLevel("warn")
                    .build();
        }
        
        if (error instanceof BusinessRuleException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .statusCode(HttpStatus.CONFLICT.value())
                    .logLevel("warn")
                    .build();
        }
        
        if (error instanceof EntityNotFoundException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .logLevel("info")
                    .build();
        }
        
        if (error instanceof DomainValidationException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .logLevel("warn")
                    .build();
        }
        
        /*if (error instanceof jakarta.validation.ValidationException) {
            return CustomErrorResponse.builder()
                    .message(error.getMessage())
                    .statusCode(HttpStatus.UNPROCESSABLE_ENTITY.value())
                    .logLevel("warn")
                    .build();
        }*/

        return CustomErrorResponse.builder()
                .message("Error interno del servidor")
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .logLevel("error")
                .build();
    }
}
