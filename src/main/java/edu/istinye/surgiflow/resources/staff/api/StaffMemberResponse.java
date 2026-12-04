package edu.istinye.surgiflow.resources.staff.api;

import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record StaffMemberResponse(UUID id, String staffCode, String role, Set<String> capabilities, boolean active, Instant createdAt) {
    public static StaffMemberResponse from(StaffMember value) {
        return new StaffMemberResponse(value.id(), value.staffCode(), value.role(), value.capabilities(), value.active(), value.createdAt());
    }
}
