package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsEntity;
import edu.istinye.surgiflow.resources.equipment.application.EquipmentItemRepository;
import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import edu.istinye.surgiflow.resources.staff.application.StaffMemberRepository;
import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Finds a qualified, conflict-free clinical team and any requested equipment. */
@Service
public class SchedulingResourceSelector {
    private static final Duration TURNOVER = Duration.ofMinutes(30);
    private final StaffMemberRepository staff;
    private final EquipmentItemRepository equipment;
    private final ScheduledRoomAssignmentRepository assignments;

    public SchedulingResourceSelector(StaffMemberRepository staff, EquipmentItemRepository equipment,
                                      ScheduledRoomAssignmentRepository assignments) {
        this.staff = staff;
        this.equipment = equipment;
        this.assignments = assignments;
    }

    public Selection select(SurgeryCase surgeryCase, FrontendCaseDetailsEntity details,
                            Instant startsAt, Instant endsAt) {
        return select(surgeryCase, details, startsAt, endsAt, false);
    }

    /**
     * Approval locks chosen staff rows in a stable order, then checks bookings again.
     * This serializes simultaneous approvals that would otherwise reserve the same person.
     */
    public Selection select(SurgeryCase surgeryCase, FrontendCaseDetailsEntity details,
                            Instant startsAt, Instant endsAt, boolean lockForApproval) {
        Instant searchStart = startsAt.minus(TURNOVER);
        Instant searchEnd = endsAt.plus(TURNOVER);
        List<ScheduledRoomAssignment> overlapping = assignments.findOverlapping(searchStart, searchEnd);
        List<StaffMember> activeStaff = staff.findAll().stream().filter(StaffMember::active).toList();
        List<UUID> chosenStaff = new ArrayList<>();
        List<UUID> chosenEquipment = new ArrayList<>();

        UUID parsedSurgeonId = null;
        if (details != null && details.getSurgeonId() != null && !details.getSurgeonId().isBlank()) {
            try {
                parsedSurgeonId = UUID.fromString(details.getSurgeonId());
            } catch (IllegalArgumentException invalidId) {
                return Selection.rejected("The linked surgeon identifier is invalid.");
            }
        }
        final UUID linkedSurgeonId = parsedSurgeonId;
        StaffMember surgeon = linkedSurgeonId == null
                ? activeStaff.stream().filter(person -> qualified(person, "SURGEON", surgeryCase)).findFirst().orElse(null)
                : activeStaff.stream().filter(person -> person.id().equals(linkedSurgeonId)).findFirst().orElse(null);
        if (surgeon == null || !qualified(surgeon, "SURGEON", surgeryCase)) {
            return Selection.rejected("No active surgeon with the required qualifications is available"
                    + (linkedSurgeonId == null ? "." : "; check the surgeon linked to this case."));
        }
        if (isBusy(surgeon.id(), overlapping, startsAt, endsAt)) {
            return Selection.rejected("The assigned surgeon already has an overlapping case.");
        }
        chosenStaff.add(surgeon.id());

        StaffMember anesthesiologist = findAvailable(activeStaff, "ANESTHESIOLOGIST", surgeryCase,
                chosenStaff, overlapping, startsAt, endsAt);
        if (anesthesiologist == null) {
            return Selection.rejected("No qualified anesthesiologist is available for this time slot.");
        }
        chosenStaff.add(anesthesiologist.id());

        StaffMember nurse = findAvailable(activeStaff, "NURSE", surgeryCase,
                chosenStaff, overlapping, startsAt, endsAt);
        if (nurse == null) {
            return Selection.rejected("No qualified nurse is available for this time slot.");
        }
        chosenStaff.add(nurse.id());

        if (details != null) {
            for (String requestedType : details.getRequiredEquipmentTypes()) {
                String type = normalize(requestedType);
                var selected = equipment.findAll().stream()
                        .filter(item -> item.active() && normalize(item.equipmentType()).equals(type))
                        .filter(item -> !chosenEquipment.contains(item.id()))
                        .filter(item -> overlapping.stream().noneMatch(assignment ->
                                assignment.equipmentIds().contains(item.id())
                                        && assignment.startsAt().isBefore(endsAt)
                                        && assignment.endsAt().isAfter(startsAt)))
                        .findFirst().orElse(null);
                if (selected == null) {
                    return Selection.rejected("No available item matches required equipment type " + requestedType + ".");
                }
                chosenEquipment.add(selected.id());
            }
        }

        if (lockForApproval) {
            List<StaffMember> lockedStaff = staff.findByIdsForUpdate(chosenStaff);
            if (lockedStaff.size() != chosenStaff.size()
                    || chosenStaff.stream().anyMatch(id -> lockedStaff.stream()
                    .noneMatch(person -> person.id().equals(id) && person.active()))) {
                return Selection.rejected("A selected staff member became inactive. Generate proposals again.");
            }
            List<EquipmentItem> lockedEquipment = chosenEquipment.isEmpty()
                    ? List.of()
                    : equipment.findByIdsForUpdate(chosenEquipment);
            if (lockedEquipment.size() != chosenEquipment.size()
                    || lockedEquipment.stream().anyMatch(item -> !item.active())) {
                return Selection.rejected("Required equipment became inactive. Generate proposals again.");
            }
            List<ScheduledRoomAssignment> latest = assignments.findOverlapping(searchStart, searchEnd);
            if (chosenStaff.stream().anyMatch(id -> isBusy(id, latest, startsAt, endsAt))) {
                return Selection.rejected("A selected staff member was booked by another approval. Generate proposals again.");
            }
            if (chosenEquipment.stream().anyMatch(id -> isEquipmentBusy(id, latest, startsAt, endsAt))) {
                return Selection.rejected("Required equipment was booked by another approval. Generate proposals again.");
            }
        }
        return new Selection(true, List.copyOf(chosenStaff), List.copyOf(chosenEquipment), null);
    }

    private static StaffMember findAvailable(List<StaffMember> people, String role, SurgeryCase surgeryCase,
                                             List<UUID> alreadyChosen, List<ScheduledRoomAssignment> overlapping,
                                             Instant startsAt, Instant endsAt) {
        return people.stream().filter(person -> qualified(person, role, surgeryCase))
                .filter(person -> !alreadyChosen.contains(person.id()))
                .filter(person -> !isBusy(person.id(), overlapping, startsAt, endsAt))
                .findFirst().orElse(null);
    }

    private static boolean qualified(StaffMember person, String requiredRole, SurgeryCase surgeryCase) {
        String role = normalize(person.role());
        boolean roleMatches = requiredRole.equals(role)
                || ("NURSE".equals(requiredRole) && "SCRUB_NURSE".equals(role));
        return person.active() && roleMatches
                && normalised(person.capabilities()).containsAll(normalised(surgeryCase.requiredCapabilities()));
    }

    private static boolean isBusy(UUID staffId, List<ScheduledRoomAssignment> overlapping,
                                  Instant startsAt, Instant endsAt) {
        return overlapping.stream().anyMatch(assignment -> assignment.staffIds().contains(staffId)
                && assignment.startsAt().isBefore(endsAt) && assignment.endsAt().isAfter(startsAt));
    }

    private static boolean isEquipmentBusy(UUID equipmentId, List<ScheduledRoomAssignment> overlapping,
                                           Instant startsAt, Instant endsAt) {
        return overlapping.stream().anyMatch(assignment -> assignment.equipmentIds().contains(equipmentId)
                && assignment.startsAt().isBefore(endsAt) && assignment.endsAt().isAfter(startsAt));
    }

    private static java.util.Set<String> normalised(java.util.Set<String> values) {
        return values.stream().map(SchedulingResourceSelector::normalize)
                .collect(java.util.stream.Collectors.toSet());
    }

    private static String normalize(String value) {
        return value.trim().toUpperCase(Locale.ROOT).replace("GENERAL_SURGERY", "GENERAL")
                .replace("LAPAROSCOPY", "LAPAROSCOPIC");
    }

    public record Selection(boolean feasible, List<UUID> staffIds, List<UUID> equipmentIds,
                            String rejectionReason) {
        static Selection rejected(String reason) {
            return new Selection(false, List.of(), List.of(), reason);
        }
    }
}
