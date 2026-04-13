package com.nconsulting.nconsultingbackend.iam.domain.model.commands;

public record SignUpCommand(
        String username,
        String password,
        String fullName,
        String email
) {
}
