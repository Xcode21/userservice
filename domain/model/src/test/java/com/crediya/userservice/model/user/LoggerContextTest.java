package com.crediya.userservice.model.user;

import com.crediya.userservice.model.user.vo.LoggerContext;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class LoggerContextTest {

    @Test
    void shouldCreateLoggerContextWithAllFields() {
        String traceId = "trace-123";
        String userId = "user-456";
        String operation = "CREATE_USER";
        
        LoggerContext context = new LoggerContext(traceId, userId, operation);
        
        assertThat(context.getTraceId()).isEqualTo(traceId);
        assertThat(context.getUserId()).isEqualTo(userId);
        assertThat(context.getOperation()).isEqualTo(operation);
    }

    @Test
    void shouldGenerateTraceIdWhenNull() {
        LoggerContext context = new LoggerContext(null, "user-123", "OPERATION");
        
        assertThat(context.getTraceId()).isNotNull();
        assertThat(context.getTraceId()).isNotEmpty();
        assertThat(context.getUserId()).isEqualTo("user-123");
        assertThat(context.getOperation()).isEqualTo("OPERATION");
    }

    @Test
    void shouldCreateLoggerContextWithOperationOnly() {
        String operation = "LOGIN";
        
        LoggerContext context = new LoggerContext(operation);
        
        assertThat(context.getTraceId()).isNotNull();
        assertThat(context.getUserId()).isNull();
        assertThat(context.getOperation()).isEqualTo(operation);
    }

    @Test
    void shouldCreateLoggerContextForOperation() {
        String operation = "UPDATE_USER";
        
        LoggerContext context = LoggerContext.forOperation(operation);
        
        assertThat(context.getTraceId()).isNotNull();
        assertThat(context.getUserId()).isNull();
        assertThat(context.getOperation()).isEqualTo(operation);
    }

    @Test
    void shouldCreateLoggerContextForUser() {
        String userId = "user-789";
        String operation = "DELETE_USER";
        
        LoggerContext context = LoggerContext.forUser(userId, operation);
        
        assertThat(context.getTraceId()).isNotNull();
        assertThat(context.getUserId()).isEqualTo(userId);
        assertThat(context.getOperation()).isEqualTo(operation);
    }

    @Test
    void shouldCreateNewContextWithDifferentOperation() {
        LoggerContext original = new LoggerContext("trace-123", "user-456", "CREATE_USER");
        
        LoggerContext newContext = original.withOperation("UPDATE_USER");
        
        assertThat(newContext.getTraceId()).isEqualTo("trace-123");
        assertThat(newContext.getUserId()).isEqualTo("user-456");
        assertThat(newContext.getOperation()).isEqualTo("UPDATE_USER");
        
        // Original no se modifica
        assertThat(original.getOperation()).isEqualTo("CREATE_USER");
    }

    @Test
    void shouldGenerateUniqueTraceIds() {
        LoggerContext context1 = LoggerContext.forOperation("OP1");
        LoggerContext context2 = LoggerContext.forOperation("OP2");
        
        assertThat(context1.getTraceId()).isNotEqualTo(context2.getTraceId());
    }

    @Test
    void shouldHandleNullValuesCorrectly() {
        LoggerContext context = new LoggerContext("trace-123", null, null);
        
        assertThat(context.getTraceId()).isEqualTo("trace-123");
        assertThat(context.getUserId()).isNull();
        assertThat(context.getOperation()).isNull();
    }

    @Test
    void shouldImplementToStringCorrectly() {
        LoggerContext context = new LoggerContext("trace-123", "user-456", "CREATE_USER");
        
        String result = context.toString();
        
        assertThat(result).contains("trace-123");
        assertThat(result).contains("user-456");
        assertThat(result).contains("CREATE_USER");
        assertThat(result).startsWith("LoggerContext{");
    }

    @Test
    void shouldHandleToStringWithNullValues() {
        LoggerContext context = new LoggerContext("trace-123", null, "OPERATION");
        
        String result = context.toString();
        
        assertThat(result).contains("trace-123");
        assertThat(result).contains("userId='null'");
        assertThat(result).contains("OPERATION");
    }
}