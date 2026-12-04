package edu.istinye.surgiflow.resources.availability.application;

import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface RoomUnavailablePeriodRepository {
    RoomUnavailablePeriod save(RoomUnavailablePeriod period);
    List<RoomUnavailablePeriod> findByRoomId(UUID roomId);
    boolean existsOverlapping(UUID roomId, Instant startsAt, Instant endsAt);
}
