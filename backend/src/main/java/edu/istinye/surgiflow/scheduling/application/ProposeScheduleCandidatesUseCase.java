package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.cases.application.SurgeryCaseNotFoundException;
import edu.istinye.surgiflow.cases.application.SurgeryCaseRepository;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.resources.availability.application.RoomUnavailablePeriodRepository;
import edu.istinye.surgiflow.resources.availability.domain.RoomUnavailablePeriod;
import edu.istinye.surgiflow.resources.application.OperatingRoomRepository;
import edu.istinye.surgiflow.resources.domain.OperatingRoom;
import edu.istinye.surgiflow.scheduling.domain.RoomExclusion;
import edu.istinye.surgiflow.scheduling.domain.ScheduleCandidate;
import edu.istinye.surgiflow.scheduling.domain.ScheduleCandidateProposal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProposeScheduleCandidatesUseCase {
    private static final Duration MAX_REQUEST_WINDOW = Duration.ofDays(31);
    private final SurgeryCaseRepository caseRepository;
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository unavailableRepository;
    private final Clock clock;

    public ProposeScheduleCandidatesUseCase(SurgeryCaseRepository caseRepository,
                                           OperatingRoomRepository roomRepository,
                                           RoomUnavailablePeriodRepository unavailableRepository,
                                           Clock clock) {
        this.caseRepository = caseRepository;
        this.roomRepository = roomRepository;
        this.unavailableRepository = unavailableRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public ScheduleCandidateProposal propose(UUID caseId, int stepMinutes, int maxCandidates) {
        if (stepMinutes < 5 || stepMinutes > 240) throw new IllegalArgumentException("stepMinutes must be between 5 and 240.");
        if (maxCandidates < 1 || maxCandidates > 100) throw new IllegalArgumentException("maxCandidates must be between 1 and 100.");

        SurgeryCase surgeryCase = caseRepository.findById(caseId)
                .orElseThrow(() -> new SurgeryCaseNotFoundException(caseId));
        if (surgeryCase.status() == edu.istinye.surgiflow.cases.domain.CaseStatus.CANCELLED
                || surgeryCase.status() == edu.istinye.surgiflow.cases.domain.CaseStatus.SCHEDULED) {
            throw new IllegalArgumentException("Candidates can only be proposed for cases awaiting scheduling.");
        }

        Instant windowStart = surgeryCase.requestedWindow().startsAt();
        Instant windowEnd = surgeryCase.requestedWindow().endsAt();
        if (Duration.between(windowStart, windowEnd).compareTo(MAX_REQUEST_WINDOW) > 0) {
            throw new IllegalArgumentException("Requested scheduling window cannot exceed 31 days.");
        }

        List<ScheduleCandidate> candidates = new ArrayList<>();
        List<RoomExclusion> excludedRooms = new ArrayList<>();
        List<OperatingRoom> rooms = roomRepository.findAll();
        Duration caseDuration = Duration.ofMinutes(surgeryCase.expectedDurationMinutes());
        Duration step = Duration.ofMinutes(stepMinutes);

        for (OperatingRoom room : rooms) {
            if (!room.active()) {
                excludedRooms.add(new RoomExclusion(room.id(), room.roomCode(), "ROOM_INACTIVE"));
                continue;
            }
            if (!room.capabilities().containsAll(surgeryCase.requiredCapabilities())) {
                var missing = new java.util.TreeSet<>(surgeryCase.requiredCapabilities());
                missing.removeAll(room.capabilities());
                excludedRooms.add(new RoomExclusion(room.id(), room.roomCode(), "MISSING_CAPABILITIES: " + String.join(", ", missing)));
                continue;
            }

            List<RoomUnavailablePeriod> blocks = unavailableRepository.findByRoomId(room.id());
            int roomCandidateCount = 0;
            for (Instant slotStart = windowStart; !slotStart.plus(caseDuration).isAfter(windowEnd); slotStart = slotStart.plus(step)) {
                Instant candidateStart = slotStart;
                Instant candidateEnd = candidateStart.plus(caseDuration);
                boolean blocked = blocks.stream().anyMatch(block ->
                        block.startsAt().isBefore(candidateEnd) && block.endsAt().isAfter(candidateStart));
                if (!blocked) {
                    candidates.add(new ScheduleCandidate(room.id(), room.roomCode(), candidateStart, candidateEnd,
                            surgeryCase.requiredCapabilities(),
                            "Room is active, has all requested capabilities, and has no recorded downtime in this interval."));
                    roomCandidateCount++;
                }
            }
            if (roomCandidateCount == 0) {
                excludedRooms.add(new RoomExclusion(room.id(), room.roomCode(), "NO_SLOT_WITHIN_WINDOW_AFTER_DOWNTIME_CHECK"));
            }
        }

        candidates.sort(Comparator.comparing(ScheduleCandidate::startsAt).thenComparing(ScheduleCandidate::roomCode));
        if (candidates.size() > maxCandidates) candidates = new ArrayList<>(candidates.subList(0, maxCandidates));
        return new ScheduleCandidateProposal(caseId, clock.instant(), stepMinutes, List.copyOf(candidates),
                List.copyOf(excludedRooms),
                "Proposal only: existing bookings, staff availability, and equipment availability are not checked yet. Approval must recheck conflicts.");
    }
}
