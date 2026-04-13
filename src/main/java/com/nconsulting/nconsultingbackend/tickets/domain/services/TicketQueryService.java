package com.nconsulting.nconsultingbackend.tickets.domain.services;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.ListTicketsQuery;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.TicketPage;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.TicketStatsSnapshot;

import java.util.List;

public interface TicketQueryService {

    TicketPage search(ListTicketsQuery query);

    /** Épicas distintas (no vacías), ordenadas, para filtros de UI. */
    List<String> listDistinctEpics();

    Ticket findById(Long id);

    TicketStatsSnapshot getGlobalStats();
}
