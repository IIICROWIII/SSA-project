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
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleCaseUseCase {
    private final SurgeryCaseRepository caseRepository;
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository unavailableRepository;
    private final ScheduledRoomAssignmentRepository assignmentRepository;
    private final Clock clock;

    public ScheduleCaseUseCase(SurgeryCaseRepository caseRepository,
                               OperatingRoomRepository roomRepository,
                               RoomUnavailablePeriodRepository unavailableRepository,
                               ScheduledRoomAssignmentRepository assignmentRepository,
                               Clock clock) {
        this.caseRepository = caseRepository;
        this.roomRepository = roomRepository;
        this.unavailableRepository = unavailableRepository;
        this.assignmentRepository = assignmentRepository;
        this.clock = clock;
    }

    @Transactional
    public ScheduledRoomAssignment schedule(UUID caseId, UUID roomId, Instant startsAt) {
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
        if (startsAt.isBefore(surgeryCase.requestedWindow().startsAt())
                || endsAt.isAfter(surgeryCase.requestedWindow().endsAt())) {
            throw new ScheduleConflictException("The selected slot is outside the case's requested time window.");
        }
        if (unavailableRepository.existsOverlapping(roomId, startsAt, endsAt)) {
            throw new ScheduleConflictException("The selected room is unavailable during the requested slot.");
        }
        if (assignmentRepository.existsRoomOverlap(roomId, startsAt, endsAt)) {
            throw new ScheduleConflictException("The selected room already has an overlapping scheduled case.");
        }

        ScheduledRoomAssignment assignment = new ScheduledRoomAssignment(UUID.randomUUID(), caseId,
                surgeryCase.caseCode(), roomId, room.roomCode(), startsAt, endsAt, clock.instant());
        ScheduledRoomAssignment saved = assignmentRepository.save(assignment);
        if (caseRepository.markAsScheduled(caseId) != 1) {
            throw new SurgeryCaseNotFoundException(caseId);
        }
        return saved;
    }
}
