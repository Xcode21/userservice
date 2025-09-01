package com.crediya.userservice.r2dbc.transaction;

import com.crediya.userservice.model.user.gateways.TransactionPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TransactionPortAdapter implements TransactionPort {

    private final TransactionalOperator transactionalOperator;

    @Override
    public <T> Mono<T> withTransaction(Mono<T> operation) {
        return transactionalOperator.transactional(operation);
    }
}