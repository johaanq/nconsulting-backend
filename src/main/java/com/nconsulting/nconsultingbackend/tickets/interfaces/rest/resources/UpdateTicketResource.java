package com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources;

import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTicketResource(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 4000) String description,
        TicketPriority priority,
        TicketStatus status,
        @Size(max = 100) String category,
        @NotNull @Min(0) Integer backlogRank,
        @Min(0) @Max(100) Integer storyPoints,
        @Size(max = 100) String epic,
        LocalDate dueDate
) {
}
