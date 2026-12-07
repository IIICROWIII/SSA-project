package edu.istinye.surgiflow.integration.frontend.cases;

import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseCommand;
import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseUseCase;
import edu.istinye.surgiflow.cases.application.GetSurgeryCaseUseCase;
import edu.istinye.surgiflow.audit.application.AuditLogService;
import edu.istinye.surgiflow.identity.domain.ApplicationUser;
import edu.istinye.surgiflow.identity.domain.UserRole;
import edu.istinye.surgiflow.cases.domain.CasePriority;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FrontendCaseFacade {
    private static final String DEMO_REQUESTER_ID = "demo-user";
    private static final ZoneId OPERATING_ZONE = ZoneId.of("Europe/Istanbul");

    private final CreateSurgeryCaseUseCase createCase;
    private final GetSurgeryCaseUseCase getCase;
    private final FrontendCaseDetailsRepository detailsRepository;
    private final AuditLogService audit;

    public FrontendCaseFacade(CreateSurgeryCaseUseCase createCase,
                              GetSurgeryCaseUseCase getCase,
                              FrontendCaseDetailsRepository detailsRepository,
                              AuditLogService audit) {
        this.createCase = createCase;
        this.getCase = getCase;
        this.detailsRepository = detailsRepository;
        this.audit = audit;
    }

    @Transactional
    public FrontendCaseResponse create(FrontendCreateCaseRequest request, ApplicationUser actor) {
        if (actor.role() == UserRole.SURGEON && (actor.staffId() == null || !actor.staffId().toString().equals(request.surgeonId()))) {
            throw new edu.istinye.surgiflow.cases.application.CaseAccessDeniedException("Surgeons may submit cases only under their linked staff account.");
        }
        CasePriority backendPriority = switch (request.priority()) {
            case ELECTIVE -> CasePriority.NORMAL;
            case URGENT -> CasePriority.HIGH;
            case EMERGENCY -> CasePriority.URGENT;
        };
        Set<String> backendCapabilities = request.requiredCapabilities().stream()
                .map(FrontendCaseFacade::toBackendCapability)
                .collect(Collectors.toUnmodifiableSet());
        RequestedWindow requestedWindow = requestedWindow(request.preferredDate(), request.preferredWindow());

        SurgeryCase created = createCase.create(new CreateSurgeryCaseCommand(
                actor.id().toString(), backendPriority, request.durationMin(), requestedWindow, backendCapabilities
        ));

        FrontendCaseDetailsEntity details = new FrontendCaseDetailsEntity(
                created.id(), request.procedure().trim(), request.surgeonId().trim(), actor.id().toString(),
                request.priority().name(), request.preferredDate(), request.preferredWindow().name(),
                request.requiredEquipmentTypes().stream().map(String::trim)
                        .map(value -> value.toUpperCase(java.util.Locale.ROOT))
                        .collect(Collectors.toUnmodifiableSet()),
                request.notes() == null || request.notes().isBlank() ? null : request.notes().trim()
        );
        detailsRepository.save(details);
        audit.record(actor, "CASE_SUBMITTED", "CASE", created.id().toString(),
                "Submitted " + created.caseCode() + " (" + request.priority() + ", " + request.durationMin() + " min)");
        return FrontendCaseResponse.from(created, details);
    }

    @Transactional(readOnly = true)
    public FrontendCaseResponse get(UUID id, ApplicationUser actor) {
        SurgeryCase surgeryCase = getCase.get(id);
        FrontendCaseDetailsEntity details = detailsRepository.findById(id).orElse(null);
        requireCanView(surgeryCase, details, actor);
        return FrontendCaseResponse.from(surgeryCase, details);
    }

    @Transactional(readOnly = true)
    public java.util.List<FrontendCaseResponse> list(ApplicationUser actor) {
        var surgeryCases = getCase.list();
        Map<UUID, FrontendCaseDetailsEntity> detailsByCase = detailsRepository
                .findAllById(surgeryCases.stream().map(SurgeryCase::id).toList())
                .stream()
                .collect(Collectors.toMap(FrontendCaseDetailsEntity::getCaseId, details -> details));
        return surgeryCases.stream()
                .filter(surgeryCase -> canView(surgeryCase, detailsByCase.get(surgeryCase.id()), actor))
                .map(surgeryCase -> FrontendCaseResponse.from(surgeryCase, detailsByCase.get(surgeryCase.id())))
                .toList();
    }

    private static void requireCanView(SurgeryCase surgeryCase, FrontendCaseDetailsEntity details, ApplicationUser actor) {
        if (!canView(surgeryCase, details, actor)) throw new edu.istinye.surgiflow.cases.application.CaseAccessDeniedException("This case is outside your access scope.");
    }

    private static boolean canView(SurgeryCase surgeryCase, FrontendCaseDetailsEntity details, ApplicationUser actor) {
        if (actor.role() != UserRole.SURGEON) return true;
        return surgeryCase.requesterReference().equals(actor.id().toString())
                || (details != null && actor.staffId() != null && details.getSurgeonId().equals(actor.staffId().toString()));
    }

    private static RequestedWindow requestedWindow(java.time.LocalDate date, FrontendPreferredWindow window) {
        LocalDateTime start = switch (window) {
            case MORNING, ANY -> date.atTime(8, 0);
            case AFTERNOON -> date.atTime(12, 0);
        };
        LocalDateTime end = switch (window) {
            case MORNING -> date.atTime(12, 0);
            case AFTERNOON, ANY -> date.atTime(18, 0);
        };
        return new RequestedWindow(start.atZone(OPERATING_ZONE).toInstant(), end.atZone(OPERATING_ZONE).toInstant());
    }

    private static String toBackendCapability(String capability) {
        return switch (capability) {
            case "GENERAL" -> "GENERAL_SURGERY";
            case "LAPAROSCOPIC" -> "LAPAROSCOPY";
            default -> capability;
        };
    }
}
