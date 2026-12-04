package edu.istinye.surgiflow.resources.application;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterOperatingRoomUseCase {
    private final OperatingRoomRepository repository;
    private final Clock clock;

    public RegisterOperatingRoomUseCase(OperatingRoomRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public OperatingRoom register(RegisterOperatingRoomCommand command) {
        String roomCode = command.roomCode().trim().toUpperCase(java.util.Locale.ROOT);
        if (repository.existsByRoomCode(roomCode)) {
            throw new DuplicateOperatingRoomCodeException(roomCode);
        }
        return repository.save(new OperatingRoom(
                UUID.randomUUID(), roomCode, command.name(), command.location(),
                command.capabilities(), true, clock.instant()
        ));
    }
}
