package edu.istinye.surgiflow.resources.application;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OperatingRoomRepository {
    OperatingRoom save(OperatingRoom room);
    Optional<OperatingRoom> findById(UUID id);
    Optional<OperatingRoom> findByIdForUpdate(UUID id);
    List<OperatingRoom> findAll();
    boolean existsByRoomCode(String roomCode);
}
