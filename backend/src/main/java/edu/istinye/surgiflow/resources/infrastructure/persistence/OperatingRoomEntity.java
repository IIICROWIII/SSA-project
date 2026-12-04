package edu.istinye.surgiflow.resources.infrastructure.persistence;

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
@Table(name = "operating_rooms")
public class OperatingRoomEntity {
    @Id
    private UUID id;

    @Column(name = "room_code", nullable = false, unique = true, length = 24)
    private String roomCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 160)
    private String location;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "operating_room_capabilities", joinColumns = @JoinColumn(name = "room_id"))
    @Column(name = "capability", nullable = false, length = 80)
    private Set<String> capabilities = new HashSet<>();

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OperatingRoomEntity() { }

    public OperatingRoomEntity(UUID id, String roomCode, String name, String location,
                               Set<String> capabilities, boolean active, Instant createdAt) {
        this.id = id;
        this.roomCode = roomCode;
        this.name = name;
        this.location = location;
        this.capabilities = new HashSet<>(capabilities);
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getRoomCode() { return roomCode; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public Set<String> getCapabilities() { return Set.copyOf(capabilities); }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
}
