package edu.istinye.surgiflow.resources.availability.application;

import edu.istinye.surgiflow.resources.application.OperatingRoomNotFoundException;
import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.availability.domain.RoomBlockReason;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateRoomUnavailablePeriodUseCase {
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository periodRepository;
    private final Clock clock;

    public CreateRoomUnavailablePeriodUseCase(OperatingRoomRepository roomRepository,
                                               RoomUnavailablePeriodRepository periodRepository,
                                               Clock clock) {
        this.roomRepository = roomRepository;
        this.periodRepository = periodRepository;
        this.clock = clock;
    }

    @Transactional
    public RoomUnavailablePeriod create(UUID roomId, Instant startsAt, Instant endsAt, RoomBlockReason reason) {
        if (roomRepository.findByIdForUpdate(roomId).isEmpty()) throw new OperatingRoomNotFoundException(roomId);
        if (!endsAt.isAfter(startsAt)) throw new IllegalArgumentException("Block end must be later than its start.");
        if (periodRepository.existsOverlapping(roomId, startsAt, endsAt)) throw new OverlappingRoomBlockException(roomId);
        return periodRepository.save(new RoomUnavailablePeriod(UUID.randomUUID(), roomId, startsAt, endsAt, reason, clock.instant()));
    }
}
