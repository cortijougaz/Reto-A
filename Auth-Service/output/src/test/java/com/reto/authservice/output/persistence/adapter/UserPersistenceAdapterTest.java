package com.reto.authservice.output.persistence.adapter;

import com.reto.authservice.core.domain.User;
import com.reto.authservice.output.persistence.entity.UserEntity;
import com.reto.authservice.output.persistence.mapper.UserPersistenceMapper;
import com.reto.authservice.output.persistence.repository.ReactiveUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private ReactiveUserRepository repository;

    private UserPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UserPersistenceAdapter(repository, Mappers.getMapper(UserPersistenceMapper.class));
    }

    @Test
    void shouldFindAndMapUserByUsername() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-08-19T20:00:00Z");
        Instant updatedAt = Instant.parse("2026-08-19T20:05:00Z");
        UserEntity entity = new UserEntity(
                id,
                "alice",
                "$2a$10$encodedPassword",
                true,
                createdAt,
                updatedAt
        );
        when(repository.findByUsername("alice")).thenReturn(Mono.just(entity));

        StepVerifier.create(adapter.findByUsername("alice"))
                .assertNext(user -> assertUser(user, id, createdAt, updatedAt))
                .verifyComplete();

        verify(repository).findByUsername("alice");
    }

    @Test
    void shouldCompleteEmptyWhenUserDoesNotExist() {
        when(repository.findByUsername("missing")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.findByUsername("missing"))
                .verifyComplete();

        verify(repository).findByUsername("missing");
    }

    private static void assertUser(User user, UUID id, Instant createdAt, Instant updatedAt) {
        org.junit.jupiter.api.Assertions.assertEquals(id, user.id());
        org.junit.jupiter.api.Assertions.assertEquals("alice", user.username());
        org.junit.jupiter.api.Assertions.assertTrue(user.enabled());
        org.junit.jupiter.api.Assertions.assertEquals(createdAt, user.createdAt());
        org.junit.jupiter.api.Assertions.assertEquals(updatedAt, user.updatedAt());
        org.junit.jupiter.api.Assertions.assertFalse(user.toString().contains(user.passwordHash()));
    }
}
