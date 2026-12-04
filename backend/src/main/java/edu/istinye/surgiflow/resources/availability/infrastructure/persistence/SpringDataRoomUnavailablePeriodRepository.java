package edu.istinye.surgiflow.resources.availability.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataRoomUnavailablePeriodRepository extends JpaRepository<RoomUnavailablePeriodEntity, UUID> {
    List<RoomUnavailablePeriodEntity> findByRoomIdOrderByStartsAtAsc(UUID roomId);
    boolean existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(UUID roomId, Instant endsAt, Instant startsAt);
}
