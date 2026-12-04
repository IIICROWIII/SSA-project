package edu.istinye.surgiflow.resources.availability.application;

import edu.istinye.surgiflow.resources.application.OperatingRoomNotFoundException;
import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListRoomUnavailablePeriodsUseCase {
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository periodRepository;
    public ListRoomUnavailablePeriodsUseCase(OperatingRoomRepository roomRepository, RoomUnavailablePeriodRepository periodRepository) {
        this.roomRepository = roomRepository; this.periodRepository = periodRepository;
    }
    @Transactional(readOnly = true)
    public List<RoomUnavailablePeriod> list(UUID roomId) {
        if (roomRepository.findById(roomId).isEmpty()) throw new OperatingRoomNotFoundException(roomId);
        return periodRepository.findByRoomId(roomId);
    }
}
