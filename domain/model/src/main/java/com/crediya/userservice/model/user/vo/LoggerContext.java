package com.crediya.userservice.model.user.vo;

import java.util.UUID;

public class LoggerContext {

    private final String traceId;
    private final String userId;
    private final String operation;

    public LoggerContext(String traceId, String userId, String operation) {
        this.traceId = (traceId != null) ? traceId : UUID.randomUUID().toString();
        this.userId = userId;
        this.operation = operation;
    }

    public LoggerContext(String operation) {
        this(null, null, operation);
    }

    public static LoggerContext forOperation(String operation) {
        return new LoggerContext(operation);
    }

    public static LoggerContext forUser(String userId, String operation) {
        return new LoggerContext(null, userId, operation);
    }


    public String getTraceId() { return traceId; }
    public String getUserId() { return userId; }
    public String getOperation() { return operation; }

    public LoggerContext withOperation(String newOperation) {
        return new LoggerContext(this.traceId, this.userId, newOperation);
    }
    @Override
    public String toString() {
        return "LoggerContext{" +
                "traceId='" + traceId + '\'' +
                ", userId='" + userId + '\'' +
                ", operation='" + operation + '\'' +
                '}';
    }

}
