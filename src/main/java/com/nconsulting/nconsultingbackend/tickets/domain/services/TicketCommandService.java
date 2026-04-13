package com.nconsulting.nconsultingbackend.tickets.domain.services;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.CreateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.UpdateTicketCommand;

public interface TicketCommandService {

    Ticket create(CreateTicketCommand command);

    Ticket update(UpdateTicketCommand command);

    void delete(Long id);
}
