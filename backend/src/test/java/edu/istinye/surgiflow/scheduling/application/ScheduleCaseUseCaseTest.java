package edu.istinye.surgiflow.scheduling.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ScheduleCaseUseCaseTest {
    private static final Instant NOW = Instant.parse("2026-12-07T08:00:00Z");
    private final SurgeryCaseRepository cases = mock(SurgeryCaseRepository.class);
    private final OperatingRoomRepository rooms = mock(OperatingRoomRepository.class);
    private final RoomUnavailablePeriodRepository downtime = mock(RoomUnavailablePeriodRepository.class);
    private final ScheduledRoomAssignmentRepository assignments = mock(ScheduledRoomAssignmentRepository.class);
    private final AuditLogService audit = mock(AuditLogService.class);
    private final FrontendCaseDetailsRepository details = mock(FrontendCaseDetailsRepository.class);
    private final SchedulingResourceSelector resources = mock(SchedulingResourceSelector.class);
    private final UUID caseId = UUID.randomUUID();
    private final UUID roomId = UUID.randomUUID();
    private final Instant start = NOW.plus(Duration.ofHours(1));
    private final SurgeryCase surgeryCase = new SurgeryCase(caseId, "SF-TEST0002", "requester", CasePriority.NORMAL,
            60, new RequestedWindow(start, start.plus(Duration.ofHours(1))), Set.of("GENERAL"),
            CaseStatus.READY_FOR_SCHEDULING, NOW);
    private final OperatingRoom room = new OperatingRoom(roomId, "OR-01", "Operating Room 1", "Floor 1",
            Set.of("GENERAL"), true, NOW);
    private ScheduleCaseUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ScheduleCaseUseCase(cases, rooms, downtime, assignments, Clock.fixed(NOW, ZoneOffset.UTC),
                audit, details, resources);
        when(cases.findByIdForUpdate(caseId)).thenReturn(Optional.of(surgeryCase));
        when(rooms.findByIdForUpdate(roomId)).thenReturn(Optional.of(room));
        when(assignments.findByCaseId(caseId)).thenReturn(Optional.empty());
        when(downtime.existsOverlapping(eq(roomId), any(Instant.class), any(Instant.class))).thenReturn(false);
        when(assignments.existsRoomOverlap(eq(roomId), any(Instant.class), any(Instant.class))).thenReturn(true);
    }

    @Test
    void approvalRechecksRoomAndTurnoverConflictBeforeSaving() {
        assertThrows(ScheduleConflictException.class, () -> useCase.schedule(caseId, roomId, start, null));

        ArgumentCaptor<Instant> occupiedUntil = ArgumentCaptor.forClass(Instant.class);
        verify(assignments).existsRoomOverlap(eq(roomId), eq(start), occupiedUntil.capture());
        assertEquals(start.plus(Duration.ofMinutes(90)), occupiedUntil.getValue());
        verify(assignments, never()).save(any());
        verify(cases, never()).markAsScheduled(caseId);
    }
}
