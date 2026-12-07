package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.cases.application.SurgeryCaseNotFoundException;
import edu.istinye.surgiflow.cases.application.SurgeryCaseRepository;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.resources.application.OperatingRoomNotFoundException;
import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.availability.application.RoomUnavailablePeriodRepository;
import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleCaseUseCase {
    private static final Duration TURNOVER = Duration.ofMinutes(30);
    private final SurgeryCaseRepository caseRepository;
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository unavailableRepository;
    private final ScheduledRoomAssignmentRepository assignmentRepository;
    private final Clock clock;
    private final AuditLogService audit;
    private final FrontendCaseDetailsRepository caseDetails;
    private final SchedulingResourceSelector resourceSelector;

    public ScheduleCaseUseCase(SurgeryCaseRepository caseRepository,
                               OperatingRoomRepository roomRepository,
                               RoomUnavailablePeriodRepository unavailableRepository,
                               ScheduledRoomAssignmentRepository assignmentRepository,
                               Clock clock, AuditLogService audit,
                               FrontendCaseDetailsRepository caseDetails, SchedulingResourceSelector resourceSelector) {
        this.caseRepository = caseRepository;
        this.roomRepository = roomRepository;
        this.unavailableRepository = unavailableRepository;
        this.assignmentRepository = assignmentRepository;
        this.clock = clock;
        this.audit = audit;
        this.caseDetails = caseDetails;
        this.resourceSelector = resourceSelector;
    }

    @Transactional
    public ScheduledRoomAssignment schedule(UUID caseId, UUID roomId, Instant startsAt, ApplicationUser actor) {
        SurgeryCase surgeryCase = caseRepository.findByIdForUpdate(caseId)
                .orElseThrow(() -> new SurgeryCaseNotFoundException(caseId));
        if (surgeryCase.status() == CaseStatus.CANCELLED || surgeryCase.status() == CaseStatus.SCHEDULED) {
            throw new ScheduleConflictException("The case is not awaiting scheduling.");
        }
        if (assignmentRepository.findByCaseId(caseId).isPresent()) {
            throw new ScheduleConflictException("The case already has a scheduled room assignment.");
        }

        OperatingRoom room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> new OperatingRoomNotFoundException(roomId));
        if (!room.active()) throw new ScheduleConflictException("The selected room is inactive.");
        if (!room.capabilities().containsAll(surgeryCase.requiredCapabilities())) {
            throw new ScheduleConflictException("The selected room does not have all capabilities required by the case.");
        }
        if (startsAt == null) throw new IllegalArgumentException("startsAt is required.");
        if (startsAt.isBefore(clock.instant())) {
            throw new ScheduleConflictException("A case cannot be scheduled in the past.");
        }

        Instant endsAt = startsAt.plus(Duration.ofMinutes(surgeryCase.expectedDurationMinutes()));
        Instant turnoverEnd = endsAt.plus(TURNOVER);
        if (startsAt.isBefore(surgeryCase.requestedWindow().startsAt())
                || endsAt.isAfter(surgeryCase.requestedWindow().endsAt())) {
            throw new ScheduleConflictException("The selected slot is outside the case's requested time window.");
        }
        if (unavailableRepository.existsOverlapping(roomId, startsAt, turnoverEnd)) {
            throw new ScheduleConflictException("The selected room is unavailable during this case or its turnover interval.");
        }
        if (assignmentRepository.existsRoomOverlap(roomId, startsAt, turnoverEnd)) {
            throw new ScheduleConflictException("The selected room already has an overlapping scheduled case.");
        }
        var selection = resourceSelector.select(surgeryCase, caseDetails.findById(caseId).orElse(null), startsAt, endsAt, true);
        if (!selection.feasible()) throw new ScheduleConflictException(selection.rejectionReason());

        ScheduledRoomAssignment assignment = new ScheduledRoomAssignment(UUID.randomUUID(), caseId,
                surgeryCase.caseCode(), roomId, room.roomCode(), startsAt, endsAt, turnoverEnd,
                selection.staffIds(), selection.equipmentIds(), AssignmentStatus.APPROVED, null, clock.instant());
        ScheduledRoomAssignment saved = assignmentRepository.save(assignment);
        if (caseRepository.markAsScheduled(caseId) != 1) {
            throw new SurgeryCaseNotFoundException(caseId);
        }
        audit.record(actor, "ASSIGNMENT_APPROVED", "ASSIGNMENT", saved.id().toString(),
                "Approved " + surgeryCase.caseCode() + " in " + room.roomCode() + " from " + startsAt + " to " + endsAt);
        return saved;
    }
}
