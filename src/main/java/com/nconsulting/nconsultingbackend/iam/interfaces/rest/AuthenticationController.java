package com.nconsulting.nconsultingbackend.iam.interfaces.rest;

import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignInCommand;
import com.nconsulting.nconsultingbackend.iam.domain.model.commands.SignUpCommand;
import com.nconsulting.nconsultingbackend.iam.domain.services.AuthenticationCommandService;
import com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources.LoginRequest;
import com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources.RegisterRequest;
import com.nconsulting.nconsultingbackend.iam.interfaces.rest.resources.TokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationCommandService authenticationCommandService;

    public AuthenticationController(AuthenticationCommandService authenticationCommandService) {
        this.authenticationCommandService = authenticationCommandService;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesión",
            description = "Público: no requiere cabecera Authorization.",
            security = {})
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        var result = authenticationCommandService.signIn(new SignInCommand(request.username(), request.password()));
        return ResponseEntity.ok(TokenResponse.from(result));
    }

    @PostMapping("/register")
    @Operation(
            summary = "Registro",
            description = "Público: no requiere cabecera Authorization.",
            security = {})
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        var result = authenticationCommandService.register(new SignUpCommand(
                request.username().trim(),
                request.password(),
                request.fullName().trim(),
                request.email().trim()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(TokenResponse.from(result));
    }
}
