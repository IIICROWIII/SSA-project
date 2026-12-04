package edu.istinye.surgiflow.resources.staff.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record StaffMember(UUID id, String staffCode, String role, Set<String> capabilities,
                          boolean active, Instant createdAt) {
    public StaffMember {
        if (id == null || createdAt == null) throw new IllegalArgumentException("Staff id and creation time are required.");
        if (staffCode == null || staffCode.isBlank()) throw new IllegalArgumentException("Staff code is required.");
        if (role == null || role.isBlank()) throw new IllegalArgumentException("Staff role is required.");
        if (capabilities == null || capabilities.isEmpty()) throw new IllegalArgumentException("At least one staff capability is required.");
        if (capabilities.stream().anyMatch(value -> value == null || value.isBlank())) throw new IllegalArgumentException("Staff capabilities cannot be blank.");
        staffCode = staffCode.trim().toUpperCase(java.util.Locale.ROOT);
        role = role.trim().toUpperCase(java.util.Locale.ROOT);
        capabilities = capabilities.stream().map(String::trim).collect(java.util.stream.Collectors.toUnmodifiableSet());
    }
}
