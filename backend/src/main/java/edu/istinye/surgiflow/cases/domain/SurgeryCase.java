package edu.istinye.surgiflow.cases.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record SurgeryCase(
        UUID id,
        String caseCode,
        String requesterReference,
        CasePriority priority,
        int expectedDurationMinutes,
        RequestedWindow requestedWindow,
        Set<String> requiredCapabilities,
        CaseStatus status,
        Instant createdAt
) {
    public SurgeryCase {
        Objects.requireNonNull(id, "id is required");
        caseCode = requireText(caseCode, "caseCode");
        requesterReference = requireText(requesterReference, "requesterReference");
        Objects.requireNonNull(priority, "priority is required");
        if (expectedDurationMinutes <= 0) {
            throw new IllegalArgumentException("Expected duration must be positive");
        }
        Objects.requireNonNull(requestedWindow, "requestedWindow is required");
        requiredCapabilities = Set.copyOf(Objects.requireNonNull(requiredCapabilities, "requiredCapabilities is required"));
        if (requiredCapabilities.stream().anyMatch(String::isBlank)) {
            throw new IllegalArgumentException("Required capabilities cannot contain blank values");
        }
        Objects.requireNonNull(status, "status is required");
        Objects.requireNonNull(createdAt, "createdAt is required");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }

}
