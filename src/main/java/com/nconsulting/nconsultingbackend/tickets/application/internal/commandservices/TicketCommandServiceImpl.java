package com.nconsulting.nconsultingbackend.tickets.application.internal.commandservices;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.CreateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.domain.model.commands.UpdateTicketCommand;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import com.nconsulting.nconsultingbackend.tickets.domain.services.TicketCommandService;
import com.nconsulting.nconsultingbackend.tickets.infrastructure.persistence.jpa.repositories.TicketRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketCommandServiceImpl implements TicketCommandService {

    private final TicketRepository ticketRepository;

    public TicketCommandServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional
    public Ticket create(CreateTicketCommand command) {
        TicketPriority p = command.priority() != null ? command.priority() : TicketPriority.MEDIUM;
        TicketStatus s = command.status() != null ? command.status() : TicketStatus.OPEN;
        Ticket ticket = new Ticket();
        ticket.setTitle(command.title().trim());
        ticket.setDescription(command.description() != null ? command.description().trim() : null);
        ticket.setPriority(p);
        ticket.setStatus(s);
        ticket.setCategory(command.category() != null ? command.category().trim() : null);
        int rank;
        if (command.backlogRank() != null) {
            rank = command.backlogRank();
        } else {
            rank = ticketRepository.findMaxBacklogRank().map(r -> r + 10).orElse(10);
        }
        ticket.setBacklogRank(rank);
        ticket.setStoryPoints(command.storyPoints());
        ticket.setEpic(trimToNull(command.epic()));
        ticket.setDueDate(command.dueDate());
        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public Ticket update(UpdateTicketCommand command) {
        Ticket ticket = ticketRepository.findById(command.id())
                .orElseThrow(() -> new EntityNotFoundException("Ticket no encontrado"));
        ticket.setTitle(command.title().trim());
        ticket.setDescription(command.description() != null ? command.description().trim() : null);
        ticket.setPriority(command.priority() != null ? command.priority() : ticket.getPriority());
        ticket.setStatus(command.status() != null ? command.status() : ticket.getStatus());
        ticket.setCategory(command.category() != null ? command.category().trim() : null);
        ticket.setBacklogRank(command.backlogRank());
        ticket.setStoryPoints(command.storyPoints());
        ticket.setEpic(trimToNull(command.epic()));
        ticket.setDueDate(command.dueDate());
        return ticketRepository.save(ticket);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new EntityNotFoundException("Ticket no encontrado");
        }
        ticketRepository.deleteById(id);
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
