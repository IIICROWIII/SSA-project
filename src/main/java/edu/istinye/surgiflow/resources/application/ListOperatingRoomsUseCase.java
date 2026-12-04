package edu.istinye.surgiflow.resources.application;

import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListOperatingRoomsUseCase {
    private final OperatingRoomRepository repository;

    public ListOperatingRoomsUseCase(OperatingRoomRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<OperatingRoom> list() {
        return repository.findAll();
    }
}
