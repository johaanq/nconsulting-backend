package com.nconsulting.nconsultingbackend.iam.domain.exception;

public class UsernameAlreadyTakenException extends RuntimeException {

    public UsernameAlreadyTakenException(String username) {
        super("El nombre de usuario ya está en uso: " + username);
    }
}
