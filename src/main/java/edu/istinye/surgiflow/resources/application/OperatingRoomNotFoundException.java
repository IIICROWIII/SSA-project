package edu.istinye.surgiflow.resources.application;

import java.util.UUID;

public class OperatingRoomNotFoundException extends RuntimeException {
    public OperatingRoomNotFoundException(UUID id) {
        super("Operating room not found: " + id);
    }
}
