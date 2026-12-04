package edu.istinye.surgiflow.resources.availability.infrastructure.persistence;

import edu.istinye.surgiflow.resources.availability.application.RoomUnavailablePeriodRepository;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class RoomUnavailablePeriodPersistenceAdapter implements RoomUnavailablePeriodRepository {
    private final SpringDataRoomUnavailablePeriodRepository repository;
    public RoomUnavailablePeriodPersistenceAdapter(SpringDataRoomUnavailablePeriodRepository repository) { this.repository = repository; }
    @Override public RoomUnavailablePeriod save(RoomUnavailablePeriod period) {
        return toDomain(repository.save(new RoomUnavailablePeriodEntity(period.id(), period.roomId(), period.startsAt(), period.endsAt(), period.reason(), period.createdAt())));
    }
    @Override public List<RoomUnavailablePeriod> findByRoomId(UUID roomId) {
        return repository.findByRoomIdOrderByStartsAtAsc(roomId).stream().map(this::toDomain).toList();
    }
    @Override public boolean existsOverlapping(UUID roomId, Instant startsAt, Instant endsAt) {
        return repository.existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(roomId, endsAt, startsAt);
    }
    private RoomUnavailablePeriod toDomain(RoomUnavailablePeriodEntity value) {
        return new RoomUnavailablePeriod(value.getId(), value.getRoomId(), value.getStartsAt(), value.getEndsAt(), value.getReason(), value.getCreatedAt());
    }
}
