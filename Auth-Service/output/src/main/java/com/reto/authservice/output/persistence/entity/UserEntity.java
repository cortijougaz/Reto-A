package com.reto.authservice.output.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("auth_user")
public record UserEntity(
        @Id UUID id,
        String username,
        @Column("password_hash") String passwordHash,
        boolean enabled,
        @Column("created_at") Instant createdAt,
        @Column("updated_at") Instant updatedAt
) {

    @Override
    public String toString() {
        return "UserEntity[id=" + id
                + ", username=" + username
                + ", passwordHash=<redacted>"
                + ", enabled=" + enabled
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt + ']';
    }
}
