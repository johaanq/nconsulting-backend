package com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources;

import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;

import java.time.Instant;
import java.time.LocalDate;

public record TicketResource(
        Long id,
        String title,
        String description,
        TicketPriority priority,
        TicketStatus status,
        String category,
        int backlogRank,
        Integer storyPoints,
        String epic,
        LocalDate dueDate,
        Instant createdAt,
        Instant updatedAt
) {
}
