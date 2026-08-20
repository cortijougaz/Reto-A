package com.reto.authservice.output.security;

import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.core.domain.User;
import com.reto.authservice.core.exception.InvalidTokenException;
import com.reto.authservice.core.port.out.TokenProviderPort;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;
import java.util.UUID;

@Component
public class JwtTokenAdapter implements TokenProviderPort {

    private static final JWSAlgorithm ALGORITHM = JWSAlgorithm.HS256;

    private final String issuer;
    private final Duration accessTokenTtl;
    private final Clock clock;
    private final MACSigner signer;
    private final MACVerifier verifier;

    public JwtTokenAdapter(JwtProperties properties, Clock clock) {
        this.issuer = requireText(properties.issuer(), "auth.jwt.issuer");
        this.accessTokenTtl = requirePositive(properties.accessTokenTtl());
        this.clock = Objects.requireNonNull(clock, "clock is required");

        byte[] secret = decodeSecret(properties.secret());
        try {
            this.signer = new MACSigner(secret);
            this.verifier = new MACVerifier(secret);
        } catch (Exception exception) {
            throw new IllegalArgumentException("AUTH_JWT_SECRET must contain at least 256 bits", exception);
        }
    }

    @Override
    public AccessToken generate(User user) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(accessTokenTtl);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(user.id().toString())
                .issuer(issuer)
                .issueTime(Date.from(issuedAt))
                .expirationTime(Date.from(expiresAt))
                .jwtID(UUID.randomUUID().toString())
                .claim("username", user.username())
                .build();
        SignedJWT signedJwt = new SignedJWT(
                new JWSHeader.Builder(ALGORITHM).type(JOSEObjectType.JWT).build(),
                claims
        );

        try {
            signedJwt.sign(signer);
            return new AccessToken(signedJwt.serialize(), issuedAt, expiresAt);
        } catch (Exception exception) {
            throw new IllegalStateException("JWT could not be generated", exception);
        }
    }

    @Override
    public AuthenticatedIdentity validate(String token) {
        try {
            SignedJWT signedJwt = SignedJWT.parse(requireText(token, "token"));
            if (!ALGORITHM.equals(signedJwt.getHeader().getAlgorithm()) || !signedJwt.verify(verifier)) {
                throw new InvalidTokenException();
            }

            JWTClaimsSet claims = signedJwt.getJWTClaimsSet();
            validateClaims(claims);
            return new AuthenticatedIdentity(
                    UUID.fromString(claims.getSubject()),
                    requireText(claims.getStringClaim("username"), "username")
            );
        } catch (InvalidTokenException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new InvalidTokenException(exception);
        }
    }

    private void validateClaims(JWTClaimsSet claims) {
        Instant now = clock.instant();
        Date issuedAt = claims.getIssueTime();
        Date expiresAt = claims.getExpirationTime();
        String jwtId = claims.getJWTID();

        if (!issuer.equals(claims.getIssuer())
                || issuedAt == null
                || expiresAt == null
                || !expiresAt.toInstant().isAfter(now)
                || issuedAt.toInstant().isAfter(now)
                || jwtId == null) {
            throw new InvalidTokenException();
        }

        UUID.fromString(jwtId);
        UUID.fromString(claims.getSubject());
    }

    private static byte[] decodeSecret(String encodedSecret) {
        try {
            return Base64.getDecoder().decode(requireText(encodedSecret, "auth.jwt.secret"));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("AUTH_JWT_SECRET must be Base64 encoded", exception);
        }
    }

    private static Duration requirePositive(Duration duration) {
        Objects.requireNonNull(duration, "auth.jwt.access-token-ttl is required");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("auth.jwt.access-token-ttl must be positive");
        }
        return duration;
    }

    private static String requireText(String value, String propertyName) {
        Objects.requireNonNull(value, propertyName + " is required");
        if (value.isBlank()) {
            throw new IllegalArgumentException(propertyName + " cannot be blank");
        }
        return value;
    }
}
