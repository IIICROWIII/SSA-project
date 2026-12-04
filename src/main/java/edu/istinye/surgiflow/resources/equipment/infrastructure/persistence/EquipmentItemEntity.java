package edu.istinye.surgiflow.resources.equipment.infrastructure.persistence;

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

@Entity @Table(name = "equipment_items")
public class EquipmentItemEntity {
    @Id private UUID id;
    @Column(name = "equipment_code", nullable = false, unique = true, length = 24) private String equipmentCode;
    @Column(name = "equipment_type", nullable = false, length = 64) private String equipmentType;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "equipment_capabilities", joinColumns = @JoinColumn(name = "equipment_id"))
    @Column(name = "capability", nullable = false, length = 80) private Set<String> capabilities = new HashSet<>();
    @Column(nullable = false) private boolean active;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected EquipmentItemEntity() { }
    public EquipmentItemEntity(UUID id, String code, String type, Set<String> capabilities, boolean active, Instant createdAt) {
        this.id = id; this.equipmentCode = code; this.equipmentType = type; this.capabilities = new HashSet<>(capabilities); this.active = active; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public String getEquipmentCode() { return equipmentCode; }
    public String getEquipmentType() { return equipmentType; }
    public Set<String> getCapabilities() { return Set.copyOf(capabilities); }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
