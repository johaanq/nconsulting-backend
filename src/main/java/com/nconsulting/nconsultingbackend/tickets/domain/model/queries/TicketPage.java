package com.nconsulting.nconsultingbackend.tickets.domain.model.queries;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;

import java.util.List;

public record TicketPage(
        List<Ticket> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
