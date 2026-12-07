package edu.istinye.surgiflow.cases.infrastructure.persistence;

import edu.istinye.surgiflow.cases.application.SurgeryCaseRepository;
import edu.istinye.surgiflow.cases.domain.RequestedWindow;
import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class SurgeryCasePersistenceAdapter implements SurgeryCaseRepository {
    private final SpringDataSurgeryCaseRepository repository;

    public SurgeryCasePersistenceAdapter(SpringDataSurgeryCaseRepository repository) {
        this.repository = repository;
    }

    @Override
    public SurgeryCase save(SurgeryCase surgeryCase) {
        SurgeryCaseEntity entity = new SurgeryCaseEntity(
                surgeryCase.id(), surgeryCase.caseCode(), surgeryCase.requesterReference(),
                surgeryCase.priority(), surgeryCase.expectedDurationMinutes(),
                surgeryCase.requestedWindow().startsAt(), surgeryCase.requestedWindow().endsAt(),
                surgeryCase.requiredCapabilities(), surgeryCase.status(), surgeryCase.createdAt()
        );
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<SurgeryCase> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public List<SurgeryCase> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<SurgeryCase> findByIdForUpdate(UUID id) {
        return repository.findByIdForUpdate(id).map(this::toDomain);
    }

    @Override
    public int markAsScheduled(UUID id) {
        return repository.findByIdForUpdate(id).map(entity -> {
            entity.markScheduled();
            return 1;
        }).orElse(0);
    }

    @Override
    public int markAsCancelled(UUID id) {
        return repository.findByIdForUpdate(id).map(entity -> { entity.markCancelled(); return 1; }).orElse(0);
    }

    private SurgeryCase toDomain(SurgeryCaseEntity entity) {
        return new SurgeryCase(
                entity.getId(), entity.getCaseCode(), entity.getRequesterReference(), entity.getPriority(),
                entity.getExpectedDurationMinutes(),
                new RequestedWindow(entity.getRequestedWindowStart(), entity.getRequestedWindowEnd()),
                entity.getRequiredCapabilities(), entity.getStatus(), entity.getCreatedAt()
        );
    }
}
