package edu.istinye.surgiflow.resources.equipment.application;

import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.time.Clock;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterEquipmentItemUseCase {
    private final EquipmentItemRepository repository;
    private final Clock clock;
    public RegisterEquipmentItemUseCase(EquipmentItemRepository repository, Clock clock) { this.repository = repository; this.clock = clock; }
    @Transactional public EquipmentItem register(String code, String type, Set<String> capabilities) {
        String normalizedCode = code.trim().toUpperCase(java.util.Locale.ROOT);
        if (repository.existsByEquipmentCode(normalizedCode)) throw new DuplicateEquipmentCodeException(normalizedCode);
        return repository.save(new EquipmentItem(UUID.randomUUID(), normalizedCode, type, capabilities, true, clock.instant()));
    }
}
