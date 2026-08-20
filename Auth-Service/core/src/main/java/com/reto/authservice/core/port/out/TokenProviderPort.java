package com.reto.authservice.core.port.out;

import com.reto.authservice.core.domain.AccessToken;
import com.reto.authservice.core.domain.AuthenticatedIdentity;
import com.reto.authservice.core.domain.User;

public interface TokenProviderPort {

    AccessToken generate(User user);

    AuthenticatedIdentity validate(String token);
}
