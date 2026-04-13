package com.nconsulting.nconsultingbackend.shared.infrastructure.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    public static final String BEARER_JWT_SCHEME = "bearer-jwt";

    @Bean
    public OpenAPI nconsultingOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("NConsulting API")
                        .description(
                                "1) Ejecuta **POST /api/auth/login** con JSON `username` y `password` (ej. admin / admin123). "
                                        + "2) Copia el valor largo de **`accessToken`** de la respuesta. "
                                        + "3) Pulsa «Authorize» y pega **solo ese token** (no el usuario ni la contraseña). "
                                        + "El candado **cerrado** en verde = token aplicado; **abierto** = sin token.")
                        .version("1.0.0"))
                .components(new Components().addSecuritySchemes(BEARER_JWT_SCHEME,
                        new SecurityScheme()
                                .name(BEARER_JWT_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description(
                                        "Pega aquí **únicamente** el JWT (cadena larga del campo `accessToken` tras POST /api/auth/login). "
                                                + "No introduzcas usuario ni contraseña: Swagger no hace login por ti.")));
    }
}
