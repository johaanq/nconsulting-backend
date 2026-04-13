package com.nconsulting.nconsultingbackend.tickets.infrastructure.persistence.jpa.repositories;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    @Query("SELECT MAX(t.backlogRank) FROM Ticket t")
    Optional<Integer> findMaxBacklogRank();

    @Query(
            "SELECT DISTINCT t.epic FROM Ticket t WHERE t.epic IS NOT NULL AND t.epic <> '' ORDER BY t.epic ASC")
    List<String> findDistinctEpicsNonEmpty();

    long countByStatus(TicketStatus status);

    long countByPriority(TicketPriority priority);

    long countByCategory(String category);

    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.category IS NULL OR t.category = ''")
    long countByCategoryIsNullOrEmpty();

    @Query("SELECT COALESCE(SUM(t.storyPoints), 0) FROM Ticket t")
    long sumStoryPoints();

    @Query("SELECT COALESCE(SUM(t.storyPoints), 0) FROM Ticket t WHERE t.status = :status")
    long sumStoryPointsByStatus(@Param("status") TicketStatus status);
}
