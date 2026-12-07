package edu.istinye.surgiflow.scheduling.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.cases.application.SurgeryCaseRepository;
import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsRepository;
import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.availability.application.RoomUnavailablePeriodRepository;
import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import edu.istinye.surgiflow.scheduling.domain.ScheduleCandidate;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProposeScheduleCandidatesUseCaseTest {
    private static final Instant NOW = Instant.parse("2026-12-07T10:00:00Z");
    private final SurgeryCaseRepository cases = mock(SurgeryCaseRepository.class);
    private final OperatingRoomRepository rooms = mock(OperatingRoomRepository.class);
    private final RoomUnavailablePeriodRepository downtime = mock(RoomUnavailablePeriodRepository.class);
    private final ScheduledRoomAssignmentRepository assignments = mock(ScheduledRoomAssignmentRepository.class);
    private final FrontendCaseDetailsRepository details = mock(FrontendCaseDetailsRepository.class);
    private final SchedulingResourceSelector resources = mock(SchedulingResourceSelector.class);
    private final AuditLogService audit = mock(AuditLogService.class);
    private final UUID roomId = UUID.randomUUID();
    private final UUID caseId = UUID.randomUUID();
    private final OperatingRoom room = new OperatingRoom(roomId, "OR-01", "Operating Room 1", "Floor 1",
            Set.of("GENERAL"), true, NOW.minus(Duration.ofDays(2)));
    private SurgeryCase surgeryCase;
    private ProposeScheduleCandidatesUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProposeScheduleCandidatesUseCase(cases, rooms, downtime, assignments, details, resources, audit,
                Clock.fixed(NOW, ZoneOffset.UTC));
        when(rooms.findAll()).thenReturn(List.of(room));
        when(downtime.findByRoomId(roomId)).thenReturn(List.of());
        when(assignments.findOverlapping(any(Instant.class), any(Instant.class))).thenReturn(List.of());
        when(assignments.existsRoomOverlap(any(UUID.class), any(Instant.class), any(Instant.class))).thenReturn(false);
        when(details.findById(caseId)).thenReturn(Optional.empty());
        when(resources.select(any(SurgeryCase.class), isNull(), any(Instant.class), any(Instant.class)))
                .thenReturn(new SchedulingResourceSelector.Selection(true, List.of(UUID.randomUUID()), List.of(), null));
    }

    @Test
    void omitsSlotsThatHaveAlreadyStarted() {
        surgeryCase = newCase(NOW.minus(Duration.ofHours(1)), NOW.plus(Duration.ofMinutes(90)));
        when(cases.findById(caseId)).thenReturn(Optional.of(surgeryCase));

        var proposal = useCase.propose(caseId, 30, 100, null);

        assertEquals(3, proposal.candidates().size());
        assertTrue(proposal.candidates().stream().allMatch(candidate -> !candidate.startsAt().isBefore(NOW)));
    }

    @Test
    void excludesRoomSlotsThatConflictWithAnExistingBookingOrTurnover() {
        surgeryCase = newCase(NOW.plus(Duration.ofHours(1)), NOW.plus(Duration.ofHours(2)));
        when(cases.findById(caseId)).thenReturn(Optional.of(surgeryCase));
        when(assignments.existsRoomOverlap(any(UUID.class), any(Instant.class), any(Instant.class))).thenReturn(true);

        var proposal = useCase.propose(caseId, 30, 100, null);

        assertTrue(proposal.candidates().isEmpty());
        assertEquals(1, proposal.excludedRooms().size());
        assertTrue(proposal.excludedRooms().getFirst().reason().contains("ROOM_ALREADY_BOOKED_OR_IN_TURNOVER"));
        verify(resources, never()).select(any(SurgeryCase.class), isNull(), any(Instant.class), any(Instant.class));
    }

    private SurgeryCase newCase(Instant startsAt, Instant endsAt) {
        return new SurgeryCase(caseId, "SF-TEST0001", "requester", CasePriority.NORMAL, 30,
                new RequestedWindow(startsAt, endsAt), Set.of("GENERAL"), CaseStatus.READY_FOR_SCHEDULING, NOW);
    }
}
