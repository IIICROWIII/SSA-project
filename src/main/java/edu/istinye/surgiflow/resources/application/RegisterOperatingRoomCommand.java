package edu.istinye.surgiflow.resources.application;

import java.util.Set;

public record RegisterOperatingRoomCommand(
        String roomCode,
        String name,
        String location,
        Set<String> capabilities
) { }
