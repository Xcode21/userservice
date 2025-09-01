package com.crediya.userservice.api.exceptions;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomErrorResponse {
    private LocalDateTime timestamp;
    private String message;
    private String path;
    private String logLevel;
    private int statusCode;
    private String errorCode;
    private int codeError;

}