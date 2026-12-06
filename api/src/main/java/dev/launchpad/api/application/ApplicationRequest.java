package dev.launchpad.api.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ApplicationRequest(
        @NotBlank @Size(max = 255) String company,
        @NotBlank @Size(max = 255) String roleTitle,
        @Size(max = 255) String location,
        @Size(max = 2048) String jobUrl,
        ApplicationSource source,
        ApplicationStatus status,
        ProcessType processType,
        @Size(max = 255) String salaryRange,
        LocalDate dateApplied,
        OffsetDateTime deadlineAt,
        @Size(max = 255) String deadlineLabel,
        String notes
) {
}