package com.nconsulting.nconsultingbackend.tickets.interfaces.rest;

import com.nconsulting.nconsultingbackend.shared.infrastructure.openapi.OpenApiConfiguration;
import com.nconsulting.nconsultingbackend.shared.interfaces.rest.dto.PageResponse;
import com.nconsulting.nconsultingbackend.tickets.domain.model.queries.ListTicketsQuery;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketPriority;
import com.nconsulting.nconsultingbackend.tickets.domain.model.valueobjects.TicketStatus;
import com.nconsulting.nconsultingbackend.tickets.domain.services.TicketCommandService;
import com.nconsulting.nconsultingbackend.tickets.domain.services.TicketQueryService;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.CreateTicketResource;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.TicketResource;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.TicketStatsResource;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.resources.UpdateTicketResource;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform.CreateTicketCommandFromResourceAssembler;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform.TicketResourceFromEntityAssembler;
import com.nconsulting.nconsultingbackend.tickets.interfaces.rest.transform.UpdateTicketCommandFromResourceAssembler;
import java.time.LocalDate;
import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/tickets")
@SecurityRequirement(name = OpenApiConfiguration.BEARER_JWT_SCHEME)
public class TicketsController {

    private final TicketCommandService ticketCommandService;
    private final TicketQueryService ticketQueryService;
    private final TicketResourceFromEntityAssembler ticketAssembler;
    private final CreateTicketCommandFromResourceAssembler createAssembler;
    private final UpdateTicketCommandFromResourceAssembler updateAssembler;

    public TicketsController(
            TicketCommandService ticketCommandService,
            TicketQueryService ticketQueryService,
            TicketResourceFromEntityAssembler ticketAssembler,
            CreateTicketCommandFromResourceAssembler createAssembler,
            UpdateTicketCommandFromResourceAssembler updateAssembler
    ) {
        this.ticketCommandService = ticketCommandService;
        this.ticketQueryService = ticketQueryService;
        this.ticketAssembler = ticketAssembler;
        this.createAssembler = createAssembler;
        this.updateAssembler = updateAssembler;
    }

    @GetMapping("/epics")
    @PreAuthorize(TicketAuthorizationExpressions.READ)
    public List<String> listEpics() {
        return ticketQueryService.listDistinctEpics();
    }

    @GetMapping
    @PreAuthorize(TicketAuthorizationExpressions.READ)
    public PageResponse<TicketResource> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String epic,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDateTo,
            @RequestParam(defaultValue = "created") String sort
    ) {
        String categoryFilter = category != null && !category.isBlank() ? category.trim() : null;
        String epicFilter = epic != null && !epic.isBlank() ? epic.trim() : null;
        var result = ticketQueryService.search(
                new ListTicketsQuery(
                        page,
                        size,
                        status,
                        priority,
                        categoryFilter,
                        epicFilter,
                        dueDateFrom,
                        dueDateTo,
                        sort));
        return new PageResponse<>(
                result.content().stream().map(ticketAssembler::toResource).toList(),
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages()
        );
    }

    @GetMapping("/stats")
    @PreAuthorize(TicketAuthorizationExpressions.READ)
    public TicketStatsResource stats() {
        var s = ticketQueryService.getGlobalStats();
        return new TicketStatsResource(
                s.total(),
                s.open(),
                s.inProgress(),
                s.inReview(),
                s.closed(),
                s.storyPointsSum(),
                s.storyPointsOpen(),
                s.storyPointsInProgress(),
                s.storyPointsInReview(),
                s.storyPointsClosed(),
                s.priorityLow(),
                s.priorityMedium(),
                s.priorityHigh(),
                s.categoryUncategorized(),
                s.categoryBug(),
                s.categoryFeature(),
                s.categoryImprovement(),
                s.categoryTechDebt(),
                s.categorySupport(),
                s.categoryDocs(),
                s.categoryOther(),
                s.categoryUnmapped()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize(TicketAuthorizationExpressions.READ)
    public TicketResource get(@PathVariable Long id) {
        return ticketAssembler.toResource(ticketQueryService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(TicketAuthorizationExpressions.WRITE)
    public TicketResource create(@Valid @RequestBody CreateTicketResource resource) {
        var ticket = ticketCommandService.create(createAssembler.toCommand(resource));
        return ticketAssembler.toResource(ticket);
    }

    @PutMapping("/{id}")
    @PreAuthorize(TicketAuthorizationExpressions.WRITE)
    public TicketResource update(@PathVariable Long id, @Valid @RequestBody UpdateTicketResource resource) {
        var ticket = ticketCommandService.update(updateAssembler.toCommand(id, resource));
        return ticketAssembler.toResource(ticket);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(TicketAuthorizationExpressions.DELETE)
    public void delete(@PathVariable Long id) {
        ticketCommandService.delete(id);
    }
}
