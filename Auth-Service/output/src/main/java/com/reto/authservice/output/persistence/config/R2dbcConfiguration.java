package com.reto.authservice.output.persistence.config;

import com.reto.authservice.output.persistence.repository.ReactiveUserRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@Configuration(proxyBeanMethods = false)
@EnableR2dbcRepositories(basePackageClasses = ReactiveUserRepository.class)
public class R2dbcConfiguration {
}
