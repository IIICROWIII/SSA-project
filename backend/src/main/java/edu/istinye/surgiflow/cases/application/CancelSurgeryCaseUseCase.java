package edu.istinye.surgiflow.cases.application;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsRepository;
import edu.istinye.surgiflow.scheduling.application.ScheduledRoomAssignmentRepository;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CancelSurgeryCaseUseCase {
    private final SurgeryCaseRepository cases;
    private final FrontendCaseDetailsRepository details;
    private final ScheduledRoomAssignmentRepository assignments;
    private final AuditLogService audit;
    private final Clock clock;

    public CancelSurgeryCaseUseCase(SurgeryCaseRepository cases, FrontendCaseDetailsRepository details,
                                    ScheduledRoomAssignmentRepository assignments, AuditLogService audit, Clock clock) {
        this.cases = cases; this.details = details; this.assignments = assignments; this.audit = audit; this.clock = clock;
    }

    @Transactional
    public SurgeryCase cancel(UUID caseId, String reason, ApplicationUser actor) {
        if (reason == null || reason.isBlank()) throw new IllegalArgumentException("A cancellation reason is required.");
        String normalizedReason = reason.trim();
        if (normalizedReason.length() > 500) throw new IllegalArgumentException("Cancellation reason cannot exceed 500 characters.");
        SurgeryCase surgeryCase = cases.findByIdForUpdate(caseId).orElseThrow(() -> new SurgeryCaseNotFoundException(caseId));
        if (surgeryCase.status() == CaseStatus.CANCELLED) throw new CaseLifecycleConflictException("This case is already cancelled.");
        if (actor.role() == UserRole.SURGEON) {
            var frontendDetails = details.findById(caseId).orElse(null);
            boolean requester = surgeryCase.requesterReference().equals(actor.id().toString());
            boolean responsibleSurgeon = frontendDetails != null && actor.staffId() != null
                    && frontendDetails.getSurgeonId().equals(actor.staffId().toString());
            if (!requester && !responsibleSurgeon) throw new CaseAccessDeniedException("Surgeons may cancel only cases they requested or are assigned to.");
        }
        if (cases.markAsCancelled(caseId) != 1) throw new SurgeryCaseNotFoundException(caseId);
        assignments.cancelByCaseId(caseId, normalizedReason);
        audit.record(actor, "CASE_CANCELLED", "CASE", caseId.toString(),
                "Cancelled " + surgeryCase.caseCode() + ": " + normalizedReason);
        return new SurgeryCase(surgeryCase.id(), surgeryCase.caseCode(), surgeryCase.requesterReference(),
                surgeryCase.priority(), surgeryCase.expectedDurationMinutes(), surgeryCase.requestedWindow(),
                surgeryCase.requiredCapabilities(), CaseStatus.CANCELLED, surgeryCase.createdAt());
    }
}
