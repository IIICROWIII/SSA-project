package edu.istinye.surgiflow.resources.api;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Aggregated resource view used by the SurgiFlow frontend. */
public record ResourceSummaryResponse(
        List<Room> rooms,
        List<Staff> staff,
        List<Equipment> equipment
) {
    public record Room(UUID id, String name, Set<String> capabilities, boolean active) { }

    public record Staff(UUID id, String name, String role, Set<String> qualifications, boolean active) { }

    public record Equipment(UUID id, String name, String type, String status) { }

    public static ResourceSummaryResponse from(List<OperatingRoom> rooms,
                                               List<StaffMember> staff,
                                               List<EquipmentItem> equipment) {
        return new ResourceSummaryResponse(
                rooms.stream().map(room -> new Room(
                        room.id(), room.name(), normalizeCapabilities(room.capabilities()), room.active()
                )).toList(),
                staff.stream().map(member -> new Staff(
                        member.id(), member.staffCode(), normalizeRole(member.role()),
                        normalizeCapabilities(member.capabilities()), member.active()
                )).toList(),
                equipment.stream().map(item -> new Equipment(
                        item.id(), item.equipmentCode(), item.equipmentType(),
                        item.active() ? "AVAILABLE" : "MAINTENANCE"
                )).toList()
        );
    }

    private static Set<String> normalizeCapabilities(Set<String> capabilities) {
        return capabilities.stream().map(capability -> switch (capability) {
            case "GENERAL_SURGERY" -> "GENERAL";
            case "LAPAROSCOPY" -> "LAPAROSCOPIC";
            default -> capability;
        }).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static String normalizeRole(String role) {
        return switch (role) {
            case "ANESTHESIA" -> "ANESTHESIOLOGIST";
            case "NURSE" -> "SCRUB_NURSE";
            default -> role;
        };
    }
}
