package com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects;

/**
 * Valores de categoría alineados con el frontend ({@code lib/ticketCategories.ts}).
 */
public final class TicketCategoryCodes {

    public static final String BUG = "BUG";
    public static final String FEATURE = "FEATURE";
    public static final String IMPROVEMENT = "IMPROVEMENT";
    public static final String TECH_DEBT = "TECH_DEBT";
    public static final String SUPPORT = "SUPPORT";
    public static final String DOCS = "DOCS";
    public static final String OTHER = "OTHER";

    private TicketCategoryCodes() {
    }
}
