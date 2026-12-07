package edu.istinye.surgiflow.cases.application;

import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Outbound persistence port; the domain and use case do not depend on JPA. */
public interface SurgeryCaseRepository {
    SurgeryCase save(SurgeryCase surgeryCase);
    Optional<SurgeryCase> findById(UUID id);
    List<SurgeryCase> findAll();
    Optional<SurgeryCase> findByIdForUpdate(UUID id);
    int markAsScheduled(UUID id);
    int markAsCancelled(UUID id);
}
