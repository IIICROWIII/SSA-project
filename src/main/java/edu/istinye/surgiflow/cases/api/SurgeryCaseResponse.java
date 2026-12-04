package edu.istinye.surgiflow.cases.api;

import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record SurgeryCaseResponse(
        UUID id,
        String caseCode,
        CasePriority priority,
        int expectedDurationMinutes,
        Instant requestedWindowStart,
        Instant requestedWindowEnd,
        Set<String> requiredCapabilities,
        CaseStatus status,
        Instant createdAt
) {
    public static SurgeryCaseResponse from(SurgeryCase surgeryCase) {
        return new SurgeryCaseResponse(
                surgeryCase.id(), surgeryCase.caseCode(), surgeryCase.priority(),
                surgeryCase.expectedDurationMinutes(), surgeryCase.requestedWindow().startsAt(),
                surgeryCase.requestedWindow().endsAt(), surgeryCase.requiredCapabilities(),
                surgeryCase.status(), surgeryCase.createdAt()
        );
    }
}
