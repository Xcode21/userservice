package com.crediya.userservice.model.user.gateways;

import com.crediya.userservice.model.user.vo.LoggerContext;

public interface LoggerPort {
    void info(String message, LoggerContext context);
    void error(String message, Throwable t, LoggerContext context);
}
