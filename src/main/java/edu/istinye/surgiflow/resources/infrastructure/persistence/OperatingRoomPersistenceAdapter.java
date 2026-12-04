package edu.istinye.surgiflow.resources.infrastructure.persistence;

import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class OperatingRoomPersistenceAdapter implements OperatingRoomRepository {
    private final SpringDataOperatingRoomRepository repository;

    public OperatingRoomPersistenceAdapter(SpringDataOperatingRoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public OperatingRoom save(OperatingRoom room) {
        return toDomain(repository.save(new OperatingRoomEntity(
                room.id(), room.roomCode(), room.name(), room.location(), room.capabilities(),
                room.active(), room.createdAt()
        )));
    }

    @Override
    public Optional<OperatingRoom> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<OperatingRoom> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id).map(this::toDomain);
    }

    @Override
    public List<OperatingRoom> findAll() {
        return repository.findAllByOrderByRoomCodeAsc().stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByRoomCode(String roomCode) {
        return repository.existsByRoomCode(roomCode);
    }

    private OperatingRoom toDomain(OperatingRoomEntity entity) {
        return new OperatingRoom(entity.getId(), entity.getRoomCode(), entity.getName(),
                entity.getLocation(), entity.getCapabilities(), entity.isActive(), entity.getCreatedAt());
    }
}
