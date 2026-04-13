package com.nconsulting.nconsultingbackend.iam.domain.model;

/**
 * Roles alineados a Scrum (prefijo ROLE_ para Spring Security).
 * <ul>
 *     <li>{@link #ADMIN} — administración técnica del sistema.</li>
 *     <li>{@link #PRODUCT_OWNER} — dueño del producto; prioriza backlog y puede eliminar ítems.</li>
 *     <li>{@link #SCRUM_MASTER} — facilitación; mismo poder operativo sobre tickets que PO en esta API.</li>
 *     <li>{@link #DEVELOPER} — equipo de desarrollo; crea y edita tickets, no elimina.</li>
 *     <li>{@link #STAKEHOLDER} — solo lectura del tablero/backlog.</li>
 * </ul>
 */
public final class IamRoleNames {

    public static final String ADMIN = "ROLE_ADMIN";
    public static final String PRODUCT_OWNER = "ROLE_PRODUCT_OWNER";
    public static final String SCRUM_MASTER = "ROLE_SCRUM_MASTER";
    public static final String DEVELOPER = "ROLE_DEVELOPER";
    public static final String STAKEHOLDER = "ROLE_STAKEHOLDER";

    private IamRoleNames() {
    }
}
