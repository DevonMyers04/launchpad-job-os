package dev.launchpad.api.application;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String company,
        String roleTitle,
        String location,
        String jobUrl,
        ApplicationSource source,
        ApplicationStatus status,
        ProcessType processType,
        String salaryRange,
        LocalDate dateApplied,
        OffsetDateTime deadlineAt,
        String deadlineLabel,
        String notes,
        boolean ghosted,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    private static final int GHOSTED_AFTER_DAYS = 45;

    public static ApplicationResponse from(Application application) {
        boolean active = application.getStatus() != ApplicationStatus.OFFER
                && application.getStatus() != ApplicationStatus.REJECTED;
        boolean stale = application.getUpdatedAt()
                .isBefore(OffsetDateTime.now().minusDays(GHOSTED_AFTER_DAYS));
        return new ApplicationResponse(
                application.getId(),
                application.getCompany(),
                application.getRoleTitle(),
                application.getLocation(),
                application.getJobUrl(),
                application.getSource(),
                application.getStatus(),
                application.getProcessType(),
                application.getSalaryRange(),
                application.getDateApplied(),
                application.getDeadlineAt(),
                application.getDeadlineLabel(),
                application.getNotes(),
                active && stale,
                application.getCreatedAt(),
                application.getUpdatedAt());
    }
}