package edu.istinye.surgiflow.scheduling.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsEntity;
import edu.istinye.surgiflow.resources.equipment.application.EquipmentItemRepository;
import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import edu.istinye.surgiflow.resources.staff.application.StaffMemberRepository;
import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import edu.istinye.surgiflow.scheduling.domain.AssignmentStatus;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SchedulingResourceSelectorTest {
    private static final Instant NOW = Instant.parse("2026-12-07T08:00:00Z");
    private final StaffMemberRepository staff = mock(StaffMemberRepository.class);
    private final EquipmentItemRepository equipment = mock(EquipmentItemRepository.class);
    private final ScheduledRoomAssignmentRepository assignments = mock(ScheduledRoomAssignmentRepository.class);
    private final SchedulingResourceSelector selector = new SchedulingResourceSelector(staff, equipment, assignments);
    private final UUID surgeonId = UUID.randomUUID();
    private final UUID anesthesiaId = UUID.randomUUID();
    private final UUID nurseId = UUID.randomUUID();
    private final UUID equipmentId = UUID.randomUUID();
    private final StaffMember surgeon = member(surgeonId, "SURGEON");
    private final StaffMember anesthesia = member(anesthesiaId, "ANESTHESIOLOGIST");
    private final StaffMember nurse = member(nurseId, "SCRUB_NURSE");
    private final EquipmentItem machine = new EquipmentItem(equipmentId, "EQ-01", "ANESTHESIA_MACHINE",
            Set.of("GENERAL"), true, NOW);
    private final SurgeryCase surgeryCase = new SurgeryCase(UUID.randomUUID(), "SF-TEST0001", "requester",
            CasePriority.NORMAL, 60, new RequestedWindow(NOW.plusSeconds(3600), NOW.plusSeconds(7200)),
            Set.of("GENERAL_SURGERY"), CaseStatus.READY_FOR_SCHEDULING, NOW);
    private final FrontendCaseDetailsEntity details = new FrontendCaseDetailsEntity(surgeryCase.id(), "Test procedure",
            surgeonId.toString(), "requester", "ELECTIVE", java.time.LocalDate.of(2026, 12, 7), "ANY",
            Set.of("ANESTHESIA_MACHINE"), null);

    @BeforeEach
    void setUp() {
        when(staff.findAll()).thenReturn(List.of(surgeon, anesthesia, nurse));
        when(equipment.findAll()).thenReturn(List.of(machine));
        when(assignments.findOverlapping(any(Instant.class), any(Instant.class))).thenReturn(List.of());
    }

    @Test
    void selectsQualifiedAvailableTeamAndRequestedEquipment() {
        var selection = selector.select(surgeryCase, details, NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertTrue(selection.feasible());
        assertEquals(Set.of(surgeonId, anesthesiaId, nurseId), Set.copyOf(selection.staffIds()));
        assertEquals(List.of(equipmentId), selection.equipmentIds());
    }

    @Test
    void approvalWithNoRequestedEquipmentDoesNotIssueAnEmptyEquipmentLockQuery() {
        FrontendCaseDetailsEntity noEquipmentDetails = new FrontendCaseDetailsEntity(surgeryCase.id(), "Test procedure",
                surgeonId.toString(), "requester", "ELECTIVE", java.time.LocalDate.of(2026, 12, 7), "ANY",
                Set.of(), null);
        when(staff.findByIdsForUpdate(anyList())).thenReturn(List.of(surgeon, anesthesia, nurse));

        var selection = selector.select(surgeryCase, noEquipmentDetails,
                NOW.plusSeconds(3600), NOW.plusSeconds(7200), true);

        assertTrue(selection.feasible());
        assertTrue(selection.equipmentIds().isEmpty());
        verify(equipment, never()).findByIdsForUpdate(anyList());
    }

    @Test
    void rejectsWhenTheLinkedSurgeonAlreadyHasAnOverlappingCase() {
        ScheduledRoomAssignment conflict = assignment(List.of(surgeonId), List.of(), NOW.plusSeconds(3500), NOW.plusSeconds(7100));
        when(assignments.findOverlapping(any(Instant.class), any(Instant.class))).thenReturn(List.of(conflict));

        var selection = selector.select(surgeryCase, details, NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertFalse(selection.feasible());
        assertTrue(selection.rejectionReason().contains("assigned surgeon already has an overlapping case"));
    }

    @Test
    void rejectsWhenTheOnlyRequiredEquipmentIsAlreadyBooked() {
        ScheduledRoomAssignment conflict = assignment(List.of(), List.of(equipmentId), NOW.plusSeconds(3500), NOW.plusSeconds(7100));
        when(assignments.findOverlapping(any(Instant.class), any(Instant.class))).thenReturn(List.of(conflict));

        var selection = selector.select(surgeryCase, details, NOW.plusSeconds(3600), NOW.plusSeconds(7200));

        assertFalse(selection.feasible());
        assertTrue(selection.rejectionReason().contains("No available item matches required equipment type"));
    }

    @Test
    void rechecksStaffBookingsAfterLockingBeforeApproval() {
        ScheduledRoomAssignment newConflict = assignment(List.of(anesthesiaId), List.of(), NOW.plusSeconds(3500), NOW.plusSeconds(7100));
        when(assignments.findOverlapping(any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(), List.of(newConflict));
        when(staff.findByIdsForUpdate(anyList())).thenReturn(List.of(surgeon, anesthesia, nurse));
        when(equipment.findByIdsForUpdate(anyList())).thenReturn(List.of(machine));

        var selection = selector.select(surgeryCase, details, NOW.plusSeconds(3600), NOW.plusSeconds(7200), true);

        assertFalse(selection.feasible());
        assertTrue(selection.rejectionReason().contains("booked by another approval"));
    }

    private static StaffMember member(UUID id, String role) {
        return new StaffMember(id, role + "-TEST", role, Set.of("GENERAL"), true, NOW);
    }

    private static ScheduledRoomAssignment assignment(List<UUID> staffIds, List<UUID> equipmentIds,
            Instant startsAt, Instant endsAt) {
        return new ScheduledRoomAssignment(UUID.randomUUID(), UUID.randomUUID(), "SF-CONFLICT", UUID.randomUUID(),
                "OR-TEST", startsAt, endsAt, endsAt.plusSeconds(1800), staffIds, equipmentIds,
                AssignmentStatus.APPROVED, null, NOW);
    }
}
