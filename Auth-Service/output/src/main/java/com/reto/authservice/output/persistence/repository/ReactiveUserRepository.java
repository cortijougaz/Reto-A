package com.reto.authservice.output.persistence.repository;

import com.reto.authservice.output.persistence.entity.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ReactiveUserRepository extends ReactiveCrudRepository<UserEntity, UUID> {

    Mono<UserEntity> findByUsername(String username);
}
