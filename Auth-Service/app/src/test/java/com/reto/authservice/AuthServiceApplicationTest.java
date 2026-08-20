package com.reto.authservice;

import com.reto.authservice.core.port.out.UserRepositoryPort;
import com.reto.authservice.output.persistence.repository.ReactiveUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.r2dbc.password=context-test-only",
        "auth.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
})
class AuthServiceApplicationTest {

    @Autowired
    private UserRepositoryPort userRepositoryPort;

    @Autowired
    private ReactiveUserRepository reactiveUserRepository;

    @Test
    void shouldLoadPersistenceComponents() {
        assertNotNull(userRepositoryPort);
        assertNotNull(reactiveUserRepository);
    }
}
