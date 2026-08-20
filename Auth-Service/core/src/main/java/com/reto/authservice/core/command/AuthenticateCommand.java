package com.reto.authservice.core.command;

import java.util.Objects;

public final class AuthenticateCommand {

    private final String username;
    private final String password;

    public AuthenticateCommand(String username, String password) {
        this.username = requireText(username, "username");
        this.password = requireText(password, "password");
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    @Override
    public String toString() {
        return "AuthenticateCommand[username=" + username + ", password=<redacted>]";
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }
}
