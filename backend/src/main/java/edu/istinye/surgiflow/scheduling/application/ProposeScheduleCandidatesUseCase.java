package edu.istinye.surgiflow.scheduling.application;

import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.cases.application.SurgeryCaseNotFoundException;
import edu.istinye.surgiflow.cases.application.SurgeryCaseRepository;
import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.integration.frontend.cases.FrontendCaseDetailsRepository;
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
    private static final Duration TURNOVER = Duration.ofMinutes(30);
    private final SurgeryCaseRepository caseRepository;
    private final OperatingRoomRepository roomRepository;
    private final RoomUnavailablePeriodRepository unavailableRepository;
    private final ScheduledRoomAssignmentRepository assignmentRepository;
    private final FrontendCaseDetailsRepository caseDetailsRepository;
    private final SchedulingResourceSelector resourceSelector;
    private final AuditLogService audit;
    private final Clock clock;

    public ProposeScheduleCandidatesUseCase(SurgeryCaseRepository caseRepository,
            OperatingRoomRepository roomRepository, RoomUnavailablePeriodRepository unavailableRepository,
            ScheduledRoomAssignmentRepository assignmentRepository, FrontendCaseDetailsRepository caseDetailsRepository,
            SchedulingResourceSelector resourceSelector, AuditLogService audit, Clock clock) {
        this.caseRepository = caseRepository; this.roomRepository = roomRepository;
        this.unavailableRepository = unavailableRepository; this.assignmentRepository = assignmentRepository;
        this.caseDetailsRepository = caseDetailsRepository; this.resourceSelector = resourceSelector;
        this.audit = audit; this.clock = clock;
    }

    @Transactional
    public ScheduleCandidateProposal propose(UUID caseId, int stepMinutes, int maxCandidates, ApplicationUser actor) {
        if (stepMinutes < 5 || stepMinutes > 240) throw new IllegalArgumentException("stepMinutes must be between 5 and 240.");
        if (maxCandidates < 1 || maxCandidates > 100) throw new IllegalArgumentException("maxCandidates must be between 1 and 100.");

        SurgeryCase surgeryCase = caseRepository.findById(caseId).orElseThrow(() -> new SurgeryCaseNotFoundException(caseId));
        if (surgeryCase.status() == CaseStatus.CANCELLED || surgeryCase.status() == CaseStatus.SCHEDULED) {
            throw new IllegalArgumentException("Candidates can only be proposed for cases awaiting scheduling.");
        }
        Instant windowStart = surgeryCase.requestedWindow().startsAt();
        Instant windowEnd = surgeryCase.requestedWindow().endsAt();
        if (Duration.between(windowStart, windowEnd).compareTo(MAX_REQUEST_WINDOW) > 0) {
            throw new IllegalArgumentException("Requested scheduling window cannot exceed 31 days.");
        }

        var details = caseDetailsRepository.findById(caseId).orElse(null);
        var rooms = roomRepository.findAll();
        var existing = assignmentRepository.findOverlapping(windowStart.minus(TURNOVER), windowEnd.plus(TURNOVER));
        List<ScheduleCandidate> candidates = new ArrayList<>();
        List<RoomExclusion> excludedRooms = new ArrayList<>();
        Duration caseDuration = Duration.ofMinutes(surgeryCase.expectedDurationMinutes());
        Duration step = Duration.ofMinutes(stepMinutes);
        Instant now = clock.instant();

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

            List<String> rejected = new ArrayList<>();
            int feasibleCount = 0;
            for (Instant slotStart = windowStart; !slotStart.plus(caseDuration).isAfter(windowEnd); slotStart = slotStart.plus(step)) {
                if (slotStart.isBefore(now)) { rejected.add("SLOT_ALREADY_STARTED"); continue; }
                Instant candidateStart = slotStart;
                Instant slotEnd = slotStart.plus(caseDuration);
                Instant turnoverEnd = slotEnd.plus(TURNOVER);
                boolean downtime = unavailableRepository.findByRoomId(room.id()).stream()
                        .anyMatch(block -> block.startsAt().isBefore(turnoverEnd) && block.endsAt().isAfter(candidateStart));
                if (downtime) { rejected.add("ROOM_DOWNTIME"); continue; }
                if (assignmentRepository.existsRoomOverlap(room.id(), slotStart, turnoverEnd)) {
                    rejected.add("ROOM_ALREADY_BOOKED_OR_IN_TURNOVER"); continue;
                }
                var resources = resourceSelector.select(surgeryCase, details, slotStart, slotEnd);
                if (!resources.feasible()) { rejected.add(resources.rejectionReason()); continue; }

                var reasons = scoringReasons(surgeryCase, windowStart, slotStart, room, existing);
                int score = score(surgeryCase, windowStart, slotStart, room, existing);
                String explanation = "Room is compatible and clear through the 30-minute turnover interval; required registered resources are currently available. "
                        + String.join(" ", reasons);
                candidates.add(new ScheduleCandidate(UUID.randomUUID(), room.id(), room.roomCode(), slotStart, slotEnd,
                        surgeryCase.requiredCapabilities(), resources.staffIds(), resources.equipmentIds(), score, reasons, explanation));
                feasibleCount++;
            }
            if (feasibleCount == 0) {
                String reason = rejected.stream().distinct().limit(3).collect(java.util.stream.Collectors.joining("; "));
                excludedRooms.add(new RoomExclusion(room.id(), room.roomCode(), reason.isBlank() ? "NO_SLOT_WITHIN_REQUESTED_WINDOW" : reason));
            }
        }
        candidates.sort(Comparator.comparingInt(ScheduleCandidate::score).reversed()
                .thenComparing(ScheduleCandidate::startsAt).thenComparing(ScheduleCandidate::roomCode));
        if (candidates.size() > maxCandidates) candidates = new ArrayList<>(candidates.subList(0, maxCandidates));
        audit.record(actor, "PROPOSALS_GENERATED", "CASE", caseId.toString(), "Generated " + candidates.size() + " feasible schedule options.");
        return new ScheduleCandidateProposal(caseId, clock.instant(), stepMinutes, List.copyOf(candidates),
                List.copyOf(excludedRooms),
                "Feasibility checks include room capability, downtime, existing room bookings and turnover, a qualified surgeon, anesthesiologist, nurse, and requested equipment. Staff availability is checked against approved assignments; shift schedules and leave calendars are not modeled yet. Approval rechecks conflicts.");
    }

    private static int score(SurgeryCase c, Instant windowStart, Instant start, OperatingRoom room,
                             List<edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment> assignments) {
        long usedMinutes = assignments.stream().filter(a -> a.roomId().equals(room.id()))
                .mapToLong(a -> Duration.between(a.startsAt(), a.endsAt()).toMinutes()).sum();
        long offsetMinutes = Duration.between(windowStart, start).toMinutes();
        int balance = (int) Math.min(50, usedMinutes / 6);
        int earlyPreference = (c.priority() == CasePriority.URGENT ? (int) Math.max(0, 30 - offsetMinutes / 30) : 0);
        return Math.max(0, Math.min(100, 100 - balance + earlyPreference));
    }

    private static List<String> scoringReasons(SurgeryCase c, Instant windowStart, Instant start, OperatingRoom room,
                                               List<edu.istinye.surgiflow.scheduling.domain.ScheduledRoomAssignment> assignments) {
        long usedMinutes = assignments.stream().filter(a -> a.roomId().equals(room.id()))
                .mapToLong(a -> Duration.between(a.startsAt(), a.endsAt()).toMinutes()).sum();
        List<String> reasons = new ArrayList<>();
        reasons.add(usedMinutes == 0 ? "Room has no other bookings in this search window." : "Room workload is considered when comparing options.");
        if (c.priority() == CasePriority.URGENT) reasons.add("Earlier feasible starts receive a priority preference.");
        else reasons.add("The ranking balances room workload and earlier feasible starts.");
        return List.copyOf(reasons);
    }
}
