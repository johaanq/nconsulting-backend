package com.nconsulting.nconsultingbackend.tickets.application.internal.queryservices;

import com.nconsulting.nconsultingbackend.tickets.domain.model.aggregates.Ticket;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.ListTicketsQuery;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.TicketPage;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.TicketStatsSnapshot;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketCategoryCodes;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import com.nconsulting.nconsultingbackend.tickets.domain.services.TicketQueryService;
import com.nconsulting.nconsultingbackend.tickets.infrastructure.persistence.jpa.repositories.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class TicketQueryServiceImpl implements TicketQueryService {

    /** Fecha sentinela para ordenar ítems sin fecha objetivo al final (ASC). */
    private static final LocalDate DUE_DATE_NULLS_LAST = LocalDate.of(9999, 12, 31);

    private final TicketRepository ticketRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public TicketQueryServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public TicketPage search(ListTicketsQuery query) {
        if ("backlog".equalsIgnoreCase(query.sort())) {
            return searchProductBacklogOrdered(query);
        }

        Specification<Ticket> spec = (root, cq, cb) -> listFilters(cb, root, query);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        var pageable = PageRequest.of(query.page(), query.size(), sort);
        var page = ticketRepository.findAll(spec, pageable);
        return new TicketPage(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    /**
     * Orden de Product Backlog (priorización típica: valor, compromiso, flujo y esfuerzo):
     * <ol>
     *     <li><strong>Estado</strong>: IN_PROGRESS, IN_REVIEW, OPEN, CLOSED (flujo tipo tablero).</li>
     *     <li><strong>Prioridad</strong>: HIGH → MEDIUM → LOW (proxy de valor / urgencia de negocio).</li>
     *     <li><strong>Fecha objetivo</strong>: antes las fechas más cercanas; sin fecha al final.</li>
     *     <li><strong>Story points</strong>: menor estimación primero (idea cercana a WSJF: mismo valor,
     *     preferir trabajo más corto); sin SP al final.</li>
     *     <li><strong>backlogRank</strong> y <strong>id</strong>: desempate manual y estable.</li>
     * </ol>
     */
    private TicketPage searchProductBacklogOrdered(ListTicketsQuery query) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Ticket> countRoot = countQuery.from(Ticket.class);
        countQuery.select(cb.count(countRoot));
        countQuery.where(listFilters(cb, countRoot, query));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        CriteriaQuery<Ticket> dataQuery = cb.createQuery(Ticket.class);
        Root<Ticket> root = dataQuery.from(Ticket.class);
        dataQuery.select(root);
        dataQuery.where(listFilters(cb, root, query));
        dataQuery.orderBy(productBacklogOrders(cb, root));

        TypedQuery<Ticket> typed = entityManager.createQuery(dataQuery);
        typed.setFirstResult(query.page() * query.size());
        typed.setMaxResults(query.size());
        List<Ticket> content = typed.getResultList();

        int totalPages = query.size() <= 0
                ? 0
                : (int) ((total + (long) query.size() - 1) / query.size());
        return new TicketPage(content, query.page(), query.size(), total, totalPages);
    }

    private List<Order> productBacklogOrders(CriteriaBuilder cb, Root<Ticket> root) {
        Expression<Integer> statusRank = cb.<Integer>selectCase()
                .when(cb.equal(root.get("status"), TicketStatus.IN_PROGRESS), cb.literal(0))
                .when(cb.equal(root.get("status"), TicketStatus.IN_REVIEW), cb.literal(1))
                .when(cb.equal(root.get("status"), TicketStatus.OPEN), cb.literal(2))
                .otherwise(cb.literal(3));

        Expression<Integer> priorityRank = cb.<Integer>selectCase()
                .when(cb.equal(root.get("priority"), TicketPriority.HIGH), cb.literal(0))
                .when(cb.equal(root.get("priority"), TicketPriority.MEDIUM), cb.literal(1))
                .otherwise(cb.literal(2));

        Expression<LocalDate> dueForSort = cb.coalesce(
                root.get("dueDate"),
                cb.literal(DUE_DATE_NULLS_LAST)
        );

        Expression<Integer> storyPointsForSort = cb.coalesce(
                root.get("storyPoints"),
                cb.literal(999_999)
        );

        return List.of(
                cb.asc(statusRank),
                cb.asc(priorityRank),
                cb.asc(dueForSort),
                cb.asc(storyPointsForSort),
                cb.asc(root.get("backlogRank")),
                cb.asc(root.get("id"))
        );
    }

    private Predicate listFilters(CriteriaBuilder cb, Root<Ticket> root, ListTicketsQuery query) {
        var predicates = new ArrayList<Predicate>();
        if (query.status() != null) {
            predicates.add(cb.equal(root.get("status"), query.status()));
        }
        if (query.priority() != null) {
            predicates.add(cb.equal(root.get("priority"), query.priority()));
        }
        if (query.category() != null && !query.category().isBlank()) {
            predicates.add(cb.equal(root.get("category"), query.category().trim()));
        }
        if (query.epic() != null && !query.epic().isBlank()) {
            if ("__NONE__".equals(query.epic())) {
                predicates.add(
                        cb.or(cb.isNull(root.get("epic")), cb.equal(root.get("epic"), "")));
            } else {
                predicates.add(cb.equal(root.get("epic"), query.epic().trim()));
            }
        }
        LocalDate from = query.dueDateFrom();
        LocalDate to = query.dueDateTo();
        if (from != null && to != null) {
            if (from.isAfter(to)) {
                LocalDate tmp = from;
                from = to;
                to = tmp;
            }
            predicates.add(cb.between(root.get("dueDate"), from, to));
        } else if (from != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("dueDate"), from));
        } else if (to != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("dueDate"), to));
        }
        if (predicates.isEmpty()) {
            return cb.conjunction();
        }
        return cb.and(predicates.toArray(Predicate[]::new));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listDistinctEpics() {
        return Collections.unmodifiableList(ticketRepository.findDistinctEpicsNonEmpty());
    }

    @Override
    @Transactional(readOnly = true)
    public Ticket findById(Long id) {
        return ticketRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ticket no encontrado"));
    }

    @Override
    @Transactional(readOnly = true)
    public TicketStatsSnapshot getGlobalStats() {
        long total = ticketRepository.count();
        long open = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long inReview = ticketRepository.countByStatus(TicketStatus.IN_REVIEW);
        long closed = ticketRepository.countByStatus(TicketStatus.CLOSED);
        long storyPointsSum = ticketRepository.sumStoryPoints();
        long storyPointsOpen = ticketRepository.sumStoryPointsByStatus(TicketStatus.OPEN);
        long storyPointsInProgress = ticketRepository.sumStoryPointsByStatus(TicketStatus.IN_PROGRESS);
        long storyPointsInReview = ticketRepository.sumStoryPointsByStatus(TicketStatus.IN_REVIEW);
        long storyPointsClosed = ticketRepository.sumStoryPointsByStatus(TicketStatus.CLOSED);

        long priorityLow = ticketRepository.countByPriority(TicketPriority.LOW);
        long priorityMedium = ticketRepository.countByPriority(TicketPriority.MEDIUM);
        long priorityHigh = ticketRepository.countByPriority(TicketPriority.HIGH);

        long categoryUncategorized = ticketRepository.countByCategoryIsNullOrEmpty();
        long categoryBug = ticketRepository.countByCategory(TicketCategoryCodes.BUG);
        long categoryFeature = ticketRepository.countByCategory(TicketCategoryCodes.FEATURE);
        long categoryImprovement = ticketRepository.countByCategory(TicketCategoryCodes.IMPROVEMENT);
        long categoryTechDebt = ticketRepository.countByCategory(TicketCategoryCodes.TECH_DEBT);
        long categorySupport = ticketRepository.countByCategory(TicketCategoryCodes.SUPPORT);
        long categoryDocs = ticketRepository.countByCategory(TicketCategoryCodes.DOCS);
        long categoryOther = ticketRepository.countByCategory(TicketCategoryCodes.OTHER);
        long categoryCounted = categoryUncategorized + categoryBug + categoryFeature + categoryImprovement
                + categoryTechDebt + categorySupport + categoryDocs + categoryOther;
        long categoryUnmapped = Math.max(0L, total - categoryCounted);

        return new TicketStatsSnapshot(
                total,
                open,
                inProgress,
                inReview,
                closed,
                storyPointsSum,
                storyPointsOpen,
                storyPointsInProgress,
                storyPointsInReview,
                storyPointsClosed,
                priorityLow,
                priorityMedium,
                priorityHigh,
                categoryUncategorized,
                categoryBug,
                categoryFeature,
                categoryImprovement,
                categoryTechDebt,
                categorySupport,
                categoryDocs,
                categoryOther,
                categoryUnmapped
        );
    }
}
