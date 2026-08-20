package com.reto.authservice.output.persistence.adapter;

import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.port.out.UserRepositoryPort;
import com.reto.authservice.output.persistence.mapper.UserPersistenceMapper;
import com.reto.authservice.output.persistence.repository.ReactiveUserRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final ReactiveUserRepository repository;
    private final UserPersistenceMapper mapper;

    public UserPersistenceAdapter(ReactiveUserRepository repository, UserPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<User> findByUsername(String username) {
        return repository.findByUsername(username)
                .map(mapper::toDomain);
    }

    @Override
    public Mono<User> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }
}
