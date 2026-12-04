package edu.istinye.surgiflow.resources.api;

import edu.istinye.surgiflow.resources.application.GetOperatingRoomUseCase;
import edu.istinye.surgiflow.resources.application.ListOperatingRoomsUseCase;
import edu.istinye.surgiflow.resources.application.RegisterOperatingRoomCommand;
import edu.istinye.surgiflow.resources.application.RegisterOperatingRoomUseCase;
import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/operating-rooms")
public class OperatingRoomController {
    private final RegisterOperatingRoomUseCase registerRoom;
    private final GetOperatingRoomUseCase getRoom;
    private final ListOperatingRoomsUseCase listRooms;

    public OperatingRoomController(RegisterOperatingRoomUseCase registerRoom,
                                   GetOperatingRoomUseCase getRoom,
                                   ListOperatingRoomsUseCase listRooms) {
        this.registerRoom = registerRoom;
        this.getRoom = getRoom;
        this.listRooms = listRooms;
    }

    @PostMapping
    public ResponseEntity<OperatingRoomResponse> register(@Valid @RequestBody RegisterOperatingRoomRequest request) {
        OperatingRoom room = registerRoom.register(new RegisterOperatingRoomCommand(
                request.roomCode(), request.name(), request.location(), request.capabilities()
        ));
        return ResponseEntity.created(URI.create("/api/v1/operating-rooms/" + room.id()))
                .body(OperatingRoomResponse.from(room));
    }

    @GetMapping
    public List<OperatingRoomResponse> list() {
        return listRooms.list().stream().map(OperatingRoomResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OperatingRoomResponse get(@PathVariable UUID id) {
        return OperatingRoomResponse.from(getRoom.get(id));
    }
}
