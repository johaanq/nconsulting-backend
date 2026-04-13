package com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
