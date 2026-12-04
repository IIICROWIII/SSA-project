package edu.istinye.surgiflow.resources.application;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetOperatingRoomUseCase {
    private final OperatingRoomRepository repository;

    public GetOperatingRoomUseCase(OperatingRoomRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public OperatingRoom get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new OperatingRoomNotFoundException(id));
    }
}
