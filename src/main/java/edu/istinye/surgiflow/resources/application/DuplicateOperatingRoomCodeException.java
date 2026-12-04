package edu.istinye.surgiflow.resources.application;

public class DuplicateOperatingRoomCodeException extends RuntimeException {
    public DuplicateOperatingRoomCodeException(String roomCode) {
        super("An operating room with code '" + roomCode + "' already exists.");
    }
}
