package edu.istinye.surgiflow.identity.domain;

import java.time.Instant;
import java.util.UUID;

public record ApplicationUser(UUID id, String displayName, String email, String passwordHash,
                              UserRole role, UUID staffId, boolean active, Instant createdAt) { }
