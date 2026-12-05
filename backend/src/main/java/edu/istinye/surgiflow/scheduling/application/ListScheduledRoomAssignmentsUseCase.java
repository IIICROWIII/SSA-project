package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListScheduledRoomAssignmentsUseCase {
    private static final ZoneId OPERATING_ZONE = ZoneId.of("Europe/Istanbul");
    private final ScheduledRoomAssignmentRepository assignments;

    public ListScheduledRoomAssignmentsUseCase(ScheduledRoomAssignmentRepository assignments) {
        this.assignments = assignments;
    }

    @Transactional(readOnly = true)
    public List<ScheduledRoomAssignment> list(LocalDate date) {
        if (date == null) return assignments.findAllOrderByStartsAt();
        var dayStart = date.atStartOfDay(OPERATING_ZONE).toInstant();
        var nextDayStart = date.plusDays(1).atStartOfDay(OPERATING_ZONE).toInstant();
        return assignments.findOverlapping(dayStart, nextDayStart);
    }
}
