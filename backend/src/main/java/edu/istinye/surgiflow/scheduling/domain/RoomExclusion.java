package edu.istinye.surgiflow.scheduling.domain;

import java.util.UUID;

public record RoomExclusion(UUID roomId, String roomCode, String reason) { }
