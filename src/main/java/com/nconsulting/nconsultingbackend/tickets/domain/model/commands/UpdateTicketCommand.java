package com.nconsulting.nconsultingbackend.tickets.domain.model.commands;

import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;

import java.time.LocalDate;

public record UpdateTicketCommand(
        Long id,
        String title,
        String description,
        TicketPriority priority,
        TicketStatus status,
        String category,
        int backlogRank,
        Integer storyPoints,
        String epic,
        LocalDate dueDate
) {
}
