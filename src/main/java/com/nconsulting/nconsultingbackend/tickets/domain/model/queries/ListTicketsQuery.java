package com.nconsulting.nconsultingbackend.tickets.domain.model.queries;

import java.time.LocalDate;

import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;

/**
 * @param sort "backlog" (orden de Product Backlog: estado, prioridad, fecha objetivo, story points,
 *             backlogRank) o "created" (por defecto: más recientes primero)
 */
public record ListTicketsQuery(
        int page,
        int size,
        TicketStatus status,
        TicketPriority priority,
        String category,
        /** Filtro exacto por épica; {@code __NONE__} = sin épica (null o vacío). */
        String epic,
        /** Inicio del rango inclusive sobre {@code dueDate} (fecha objetivo). */
        LocalDate dueDateFrom,
        /** Fin del rango inclusive sobre {@code dueDate}. */
        LocalDate dueDateTo,
        String sort
) {
}
