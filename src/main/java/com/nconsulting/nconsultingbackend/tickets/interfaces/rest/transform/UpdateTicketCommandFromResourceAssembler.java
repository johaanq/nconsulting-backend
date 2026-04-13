package com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform;

import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.UpdateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.UpdateTicketResource;
import org.springframework.stereotype.Component;

@Component
public class UpdateTicketCommandFromResourceAssembler {

    public UpdateTicketCommand toCommand(Long id, UpdateTicketResource resource) {
        return new UpdateTicketCommand(
                id,
                resource.title(),
                resource.description(),
                resource.priority(),
                resource.status(),
                resource.category(),
                resource.backlogRank(),
                resource.storyPoints(),
                resource.epic(),
                resource.dueDate()
        );
    }
}
