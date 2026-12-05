package edu.istinye.surgiflow.scheduling.api;

import edu.istinye.surgiflow.scheduling.application.ListScheduledRoomAssignmentsUseCase;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/assignments")
public class ListScheduledRoomAssignmentsController {
    private final ListScheduledRoomAssignmentsUseCase listAssignments;

    public ListScheduledRoomAssignmentsController(ListScheduledRoomAssignmentsUseCase listAssignments) {
        this.listAssignments = listAssignments;
    }

    @GetMapping
    public List<FrontendAssignmentResponse> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return listAssignments.list(date).stream().map(FrontendAssignmentResponse::from).toList();
    }
}
