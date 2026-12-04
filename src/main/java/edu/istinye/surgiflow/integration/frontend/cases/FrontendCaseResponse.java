package edu.istinye.surgiflow.integration.frontend.cases;

import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record FrontendCaseResponse(
        UUID id,
        String code,
        String procedure,
        String surgeonId,
        String requestedById,
        String priority,
        int durationMin,
        Set<String> requiredCapabilities,
        Set<String> requiredEquipmentTypes,
        LocalDate preferredDate,
        String preferredWindow,
        String status,
        Instant createdAt,
        String notes
) {
    public static FrontendCaseResponse from(SurgeryCase surgeryCase, FrontendCaseDetailsEntity details) {
        if (details == null) {
            return new FrontendCaseResponse(
                    surgeryCase.id(), surgeryCase.caseCode(), "Unspecified procedure",
                    surgeryCase.requesterReference(), surgeryCase.requesterReference(),
                    priorityOf(surgeryCase), surgeryCase.expectedDurationMinutes(),
                    normalizeCapabilities(surgeryCase.requiredCapabilities()), Set.of(),
                    surgeryCase.requestedWindow().startsAt().atZone(java.time.ZoneOffset.UTC).toLocalDate(),
                    "ANY", statusOf(surgeryCase.status()), surgeryCase.createdAt(), null
            );
        }
        return new FrontendCaseResponse(
                surgeryCase.id(), surgeryCase.caseCode(), details.getProcedure(), details.getSurgeonId(),
                details.getRequestedById(), details.getPriority(), surgeryCase.expectedDurationMinutes(),
                normalizeCapabilities(surgeryCase.requiredCapabilities()), details.getRequiredEquipmentTypes(),
                details.getPreferredDate(), details.getPreferredWindow(), statusOf(surgeryCase.status()),
                surgeryCase.createdAt(), details.getNotes()
        );
    }

    private static String priorityOf(SurgeryCase surgeryCase) {
        return switch (surgeryCase.priority()) {
            case LOW, NORMAL -> "ELECTIVE";
            case HIGH -> "URGENT";
            case URGENT -> "EMERGENCY";
        };
    }

    private static String statusOf(CaseStatus status) {
        return switch (status) {
            case REQUESTED, READY_FOR_SCHEDULING -> "SUBMITTED";
            case SCHEDULED -> "SCHEDULED";
            case CANCELLED -> "CANCELLED";
        };
    }

    private static Set<String> normalizeCapabilities(Set<String> capabilities) {
        return capabilities.stream().map(capability -> switch (capability) {
            case "GENERAL_SURGERY" -> "GENERAL";
            case "LAPAROSCOPY" -> "LAPAROSCOPIC";
            default -> capability;
        }).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
