package edu.istinye.surgiflow.identity.api;

import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import java.util.UUID;

public record UserSummaryResponse(UUID id, String name, String email, String role, UUID staffId) {
    public static UserSummaryResponse from(ApplicationUser user) {
        return new UserSummaryResponse(user.id(), user.displayName(), user.email(), user.role().name(), user.staffId());
    }
}
