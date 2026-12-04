package edu.istinye.surgiflow.scheduling.domain;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ScheduleCandidate(UUID roomId, String roomCode, Instant startsAt, Instant endsAt,
                                Set<String> matchedCapabilities, String explanation) { }
