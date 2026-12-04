package edu.istinye.surgiflow.resources.availability.application;

import java.util.UUID;

public class OverlappingRoomBlockException extends RuntimeException {
    public OverlappingRoomBlockException(UUID roomId) { super("The room already has an unavailable period overlapping this time range: " + roomId); }
}
