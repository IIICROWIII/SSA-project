package edu.istinye.surgiflow.integration.frontend.cases;

import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseCommand;
import edu.istinye.surgiflow.cases.application.CreateSurgeryCaseUseCase;
import edu.istinye.surgiflow.cases.application.GetSurgeryCaseUseCase;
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

    public FrontendCaseFacade(CreateSurgeryCaseUseCase createCase,
                              GetSurgeryCaseUseCase getCase,
                              FrontendCaseDetailsRepository detailsRepository) {
        this.createCase = createCase;
        this.getCase = getCase;
        this.detailsRepository = detailsRepository;
    }

    @Transactional
    public FrontendCaseResponse create(FrontendCreateCaseRequest request) {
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
                DEMO_REQUESTER_ID, backendPriority, request.durationMin(), requestedWindow, backendCapabilities
        ));

        FrontendCaseDetailsEntity details = new FrontendCaseDetailsEntity(
                created.id(), request.procedure().trim(), request.surgeonId().trim(), DEMO_REQUESTER_ID,
                request.priority().name(), request.preferredDate(), request.preferredWindow().name(),
                request.requiredEquipmentTypes().stream().map(String::trim)
                        .map(value -> value.toUpperCase(java.util.Locale.ROOT))
                        .collect(Collectors.toUnmodifiableSet()),
                request.notes() == null || request.notes().isBlank() ? null : request.notes().trim()
        );
        detailsRepository.save(details);
        return FrontendCaseResponse.from(created, details);
    }

    @Transactional(readOnly = true)
    public FrontendCaseResponse get(UUID id) {
        SurgeryCase surgeryCase = getCase.get(id);
        return FrontendCaseResponse.from(surgeryCase, detailsRepository.findById(id).orElse(null));
    }

    @Transactional(readOnly = true)
    public java.util.List<FrontendCaseResponse> list() {
        var surgeryCases = getCase.list();
        Map<UUID, FrontendCaseDetailsEntity> detailsByCase = detailsRepository
                .findAllById(surgeryCases.stream().map(SurgeryCase::id).toList())
                .stream()
                .collect(Collectors.toMap(FrontendCaseDetailsEntity::getCaseId, details -> details));
        return surgeryCases.stream()
                .map(surgeryCase -> FrontendCaseResponse.from(surgeryCase, detailsByCase.get(surgeryCase.id())))
                .toList();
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
