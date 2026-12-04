package edu.istinye.surgiflow.cases.application;

import edu.istinye.surgiflow.cases.domain.SurgeryCase;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetSurgeryCaseUseCase {
    private final SurgeryCaseRepository repository;

    public GetSurgeryCaseUseCase(SurgeryCaseRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public SurgeryCase get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new SurgeryCaseNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<SurgeryCase> list() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(SurgeryCase::createdAt).reversed())
                .toList();
    }
}
