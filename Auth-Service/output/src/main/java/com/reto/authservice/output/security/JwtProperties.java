package com.reto.authservice.output.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "auth.jwt")
public record JwtProperties(String issuer, Duration accessTokenTtl, String secret) {
}
