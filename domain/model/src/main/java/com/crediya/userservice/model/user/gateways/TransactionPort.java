package com.crediya.userservice.model.user.gateways;

import reactor.core.publisher.Mono;

public interface TransactionPort {
    <T> Mono<T> withTransaction(Mono<T> operation);
}