package com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform;

import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.CreateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.CreateTicketResource;
import org.springframework.stereotype.Component;

@Component
public class CreateTicketCommandFromResourceAssembler {

    public CreateTicketCommand toCommand(CreateTicketResource resource) {
        return new CreateTicketCommand(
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
