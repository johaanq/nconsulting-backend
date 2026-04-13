package com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.TicketResource;
import org.springframework.stereotype.Component;

@Component
public class TicketResourceFromEntityAssembler {

    public TicketResource toResource(Ticket ticket) {
        return new TicketResource(
                ticket.getId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCategory(),
                ticket.getBacklogRank(),
                ticket.getStoryPoints(),
                ticket.getEpic(),
                ticket.getDueDate(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
