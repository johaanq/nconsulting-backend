package com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.nconsulting.nconsultingbackend.iam.domain.model.AuthenticationResult;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record TokenResponse(
        String accessToken,
        String tokenType,
        /** Segundos hasta expiración (estilo OAuth2). */
        long expiresIn,
        String username,
        String fullName,
        String email,
        List<String> roles
) {
    public static TokenResponse from(AuthenticationResult result) {
        return new TokenResponse(
                result.accessToken(),
                "Bearer",
                result.expiresInSeconds(),
                result.username(),
                result.fullName(),
                result.email(),
                result.roles()
        );
    }
}
