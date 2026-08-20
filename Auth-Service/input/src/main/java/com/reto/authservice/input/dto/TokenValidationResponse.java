package com.reto.authservice.input.dto;

import java.util.UUID;

public record TokenValidationResponse(boolean active, UUID subject, String username) {
}
