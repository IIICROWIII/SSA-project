package edu.istinye.surgiflow.identity.api;

import java.time.Instant;

public record LoginResponse(UserSummaryResponse user, String token, Instant expiresAt) { }
