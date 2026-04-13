package com.nconsulting.nconsultingbackend.tickets.domain.model.queries;

public record TicketStatsSnapshot(
        long total,
        long open,
        long inProgress,
        long inReview,
        long closed,
        long storyPointsSum,
        long storyPointsOpen,
        long storyPointsInProgress,
        long storyPointsInReview,
        long storyPointsClosed,
        long priorityLow,
        long priorityMedium,
        long priorityHigh,
        long categoryUncategorized,
        long categoryBug,
        long categoryFeature,
        long categoryImprovement,
        long categoryTechDebt,
        long categorySupport,
        long categoryDocs,
        long categoryOther,
        long categoryUnmapped
) {
}
