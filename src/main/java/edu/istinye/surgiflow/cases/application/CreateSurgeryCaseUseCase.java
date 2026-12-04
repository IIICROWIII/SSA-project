package edu.istinye.surgiflow.cases.application;

import edu.istinye.surgiflow.cases.domain.CaseStatus;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.time.Clock;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateSurgeryCaseUseCase {
    private final SurgeryCaseRepository repository;
    private final Clock clock;

    public CreateSurgeryCaseUseCase(SurgeryCaseRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public SurgeryCase create(CreateSurgeryCaseCommand command) {
        UUID id = UUID.randomUUID();
        String code = "SF-" + id.toString().substring(0, 8).replace("-", "").toUpperCase(Locale.ROOT);
        SurgeryCase surgeryCase = new SurgeryCase(
                id,
                code,
                command.requesterReference(),
                command.priority(),
                command.expectedDurationMinutes(),
                command.requestedWindow(),
                command.requiredCapabilities(),
                CaseStatus.REQUESTED,
                clock.instant()
        );
        return repository.save(surgeryCase);
    }
}
