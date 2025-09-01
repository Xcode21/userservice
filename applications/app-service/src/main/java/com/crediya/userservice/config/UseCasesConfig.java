package com.crediya.userservice.config;

import com.crediya.userservice.service.UserApplicationService;
import com.crediya.userservice.usecase.registeruser.RegisterUserUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.reactive.TransactionalOperator;

@Configuration
@ComponentScan(basePackages = {"com.crediya.userservice.usecase", "com.crediya.userservice.service"},
        includeFilters = {
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$"),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+ApplicationService$")
        },
        useDefaultFilters = false)
@EnableTransactionManagement
public class UseCasesConfig {

    @Bean
    public UserApplicationService userApplicationService(RegisterUserUseCase registerUserUseCase, TransactionalOperator transactionalOperator) {
        return new UserApplicationService(registerUserUseCase, transactionalOperator);
    }
}
