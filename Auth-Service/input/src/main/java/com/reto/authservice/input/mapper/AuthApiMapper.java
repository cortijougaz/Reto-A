package com.reto.authservice.input.mapper;

import com.reto.authservice.core.command.AuthenticateCommand;
import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.input.dto.TokenRequest;
import com.reto.authservice.input.dto.TokenResponse;
import com.reto.authservice.input.dto.TokenValidationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AuthApiMapper {

    AuthenticateCommand toCommand(TokenRequest request);

    @Mapping(target = "accessToken", source = "value")
    @Mapping(target = "tokenType", constant = "Bearer")
    TokenResponse toResponse(AccessToken token);

    @Mapping(target = "active", constant = "true")
    @Mapping(target = "subject", source = "userId")
    TokenValidationResponse toResponse(AuthenticatedIdentity identity);
}
