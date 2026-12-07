package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.application.ScheduleCaseUseCase;
import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestAttribute;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.shared.ApiAuthenticationInterceptor;

@RestController
@RequestMapping("/api/v1/schedule-assignments")
public class ScheduleCaseController {
    private final ScheduleCaseUseCase scheduleCase;
    public ScheduleCaseController(ScheduleCaseUseCase scheduleCase) { this.scheduleCase = scheduleCase; }

    @PostMapping
    public ResponseEntity<ScheduledRoomAssignmentResponse> schedule(@Valid @RequestBody ScheduleCaseRequest request,
            @RequestAttribute(ApiAuthenticationInterceptor.USER_ATTRIBUTE) ApplicationUser actor) {
        ScheduledRoomAssignment assignment = scheduleCase.schedule(request.caseId(), request.roomId(), request.startsAt(), actor);
        return ResponseEntity.created(URI.create("/api/v1/schedule-assignments/" + assignment.id()))
                .body(ScheduledRoomAssignmentResponse.from(assignment));
    }
}
