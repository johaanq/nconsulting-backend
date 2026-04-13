package com.nconsulting.nconsultingbackend.iam.domain.model;

import java.util.List;

public record AuthenticationResult(
        String accessToken,
        long expiresInSeconds,
        String username,
        String fullName,
        String email,
        List<String> roles
) {
}
