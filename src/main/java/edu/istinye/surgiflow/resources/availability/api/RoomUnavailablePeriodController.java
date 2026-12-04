package edu.istinye.surgiflow.resources.availability.api;

import edu.istinye.surgiflow.resources.availability.application.CreateRoomUnavailablePeriodUseCase;
import edu.istinye.surgiflow.resources.availability.application.ListRoomUnavailablePeriodsUseCase;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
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
@RequestMapping("/api/v1/operating-rooms/{roomId}/unavailability")
public class RoomUnavailablePeriodController {
    private final CreateRoomUnavailablePeriodUseCase create;
    private final ListRoomUnavailablePeriodsUseCase list;
    public RoomUnavailablePeriodController(CreateRoomUnavailablePeriodUseCase create, ListRoomUnavailablePeriodsUseCase list) {
        this.create=create; this.list=list;
    }
    @PostMapping public ResponseEntity<RoomUnavailablePeriodResponse> create(@PathVariable UUID roomId,
            @Valid @RequestBody CreateRoomUnavailablePeriodRequest request) {
        RoomUnavailablePeriod value = create.create(roomId, request.startsAt(), request.endsAt(), request.reason());
        return ResponseEntity.created(URI.create("/api/v1/operating-rooms/" + roomId + "/unavailability/" + value.id()))
                .body(RoomUnavailablePeriodResponse.from(value));
    }
    @GetMapping public List<RoomUnavailablePeriodResponse> list(@PathVariable UUID roomId) {
        return list.list(roomId).stream().map(RoomUnavailablePeriodResponse::from).toList();
    }
}
