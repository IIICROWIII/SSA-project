package edu.istinye.surgiflow.scheduling.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ScheduleCandidateProposal(UUID caseId, Instant generatedAt, int stepMinutes,
                                       List<ScheduleCandidate> candidates,
                                       List<RoomExclusion> excludedRooms,
                                       String scopeNote) { }
