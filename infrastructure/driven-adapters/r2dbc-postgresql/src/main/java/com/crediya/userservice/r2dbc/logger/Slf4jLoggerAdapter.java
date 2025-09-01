package com.crediya.userservice.r2dbc.logger;


import com.crediya.userservice.model.user.gateways.LoggerPort;
import com.crediya.userservice.model.user.vo.LoggerContext;
import lombok.extern.log4j.Log4j;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.spi.LoggerAdapter;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class Slf4jLoggerAdapter implements LoggerPort {

    @Override
    public void info(String message, LoggerContext context) {
        MDC.put("traceId", context.getTraceId());
        MDC.put("userId", context.getUserId());
        MDC.put("operation", context.getOperation());
        log.info(message);
        MDC.clear();
    }

    @Override
    public void error(String message, Throwable t, LoggerContext context) {
        MDC.put("traceId", context.getTraceId());
        log.error(message, t);
        MDC.clear();
    }
}
