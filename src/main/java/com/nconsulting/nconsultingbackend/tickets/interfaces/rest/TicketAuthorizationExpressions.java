package com.nconsulting.nconsultingbackend.tickets.interfaces.rest;

/**
 * Expresiones {@link org.springframework.security.access.prepost.PreAuthorize} para tickets.
 * Incluye {@code USER} por compatibilidad con BD antiguas que solo tenían {@code ROLE_USER}.
 */
public final class TicketAuthorizationExpressions {

    public static final String READ =
            "hasAnyRole('USER','STAKEHOLDER','DEVELOPER','SCRUM_MASTER','PRODUCT_OWNER','ADMIN')";

    public static final String WRITE =
            "hasAnyRole('USER','DEVELOPER','SCRUM_MASTER','PRODUCT_OWNER','ADMIN')";

    public static final String DELETE = "hasAnyRole('SCRUM_MASTER','PRODUCT_OWNER','ADMIN')";

    private TicketAuthorizationExpressions() {
    }
}
