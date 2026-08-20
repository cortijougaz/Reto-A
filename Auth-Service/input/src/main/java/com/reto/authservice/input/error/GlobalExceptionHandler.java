package com.reto.authservice.input.error;

import com.reto.authservice.core.exception.InvalidCredentialsException;
import com.reto.authservice.core.exception.InvalidTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({InvalidCredentialsException.class, InvalidTokenException.class})
    public Mono<ProblemDetail> handleUnauthorized(RuntimeException exception, ServerWebExchange exchange) {
        return Mono.just(problem(
                HttpStatus.UNAUTHORIZED,
                "Authentication failed",
                exception.getMessage(),
                exchange
        ));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ProblemDetail> handleValidation(WebExchangeBindException exception, ServerWebExchange exchange) {
        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                "One or more fields are invalid",
                exchange
        );
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getFieldErrors().forEach(error -> fieldErrors.putIfAbsent(
                error.getField(),
                error.getDefaultMessage()
        ));
        problem.setProperty("errors", fieldErrors);
        return Mono.just(problem);
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ProblemDetail> handleInvalidInput(ServerWebInputException exception, ServerWebExchange exchange) {
        return Mono.just(problem(
                HttpStatus.BAD_REQUEST,
                "Invalid request",
                "The request body or headers are invalid",
                exchange
        ));
    }

    private static ProblemDetail problem(
            HttpStatus status,
            String title,
            String detail,
            ServerWebExchange exchange
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create("urn:problem:auth:" + status.value()));
        problem.setInstance(exchange.getRequest().getURI());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
