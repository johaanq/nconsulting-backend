package com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 100) String username,
        @NotBlank
        @Size(min = 8, max = 128)
        @Pattern(
                regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
                message = "debe incluir al menos una letra y un número"
        )
        String password,
        @NotBlank String confirmPassword,
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Size(max = 200) @Email(message = "debe ser un email válido") String email
) {
}
