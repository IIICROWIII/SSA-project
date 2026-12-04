package edu.istinye.surgiflow.resources.staff.infrastructure.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "staff_members")
public class StaffMemberEntity {
    @Id private UUID id;
    @Column(name = "staff_code", nullable = false, unique = true, length = 24) private String staffCode;
    @Column(nullable = false, length = 32) private String role;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "staff_capabilities", joinColumns = @JoinColumn(name = "staff_id"))
    @Column(name = "capability", nullable = false, length = 80)
    private Set<String> capabilities = new HashSet<>();
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected StaffMemberEntity() { }
    public StaffMemberEntity(UUID id, String code, String role, Set<String> capabilities, boolean active, Instant createdAt) {
        this.id = id; this.staffCode = code; this.role = role; this.capabilities = new HashSet<>(capabilities);
        this.active = active; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public String getStaffCode() { return staffCode; }
    public String getRole() { return role; }
    public Set<String> getCapabilities() { return Set.copyOf(capabilities); }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
