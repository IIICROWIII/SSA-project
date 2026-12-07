package edu.istinye.surgiflow.resources.equipment.infrastructure.persistence;

import edu.istinye.surgiflow.resources.equipment.application.EquipmentItemRepository;
import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class EquipmentItemPersistenceAdapter implements EquipmentItemRepository {
    private final SpringDataEquipmentItemRepository repository;
    public EquipmentItemPersistenceAdapter(SpringDataEquipmentItemRepository repository) { this.repository = repository; }
    @Override public EquipmentItem save(EquipmentItem item) {
        return toDomain(repository.save(new EquipmentItemEntity(item.id(), item.equipmentCode(), item.equipmentType(), item.capabilities(), item.active(), item.createdAt())));
    }
    @Override public List<EquipmentItem> findAll() { return repository.findAllByOrderByEquipmentCodeAsc().stream().map(this::toDomain).toList(); }
    @Override public List<EquipmentItem> findByIdsForUpdate(List<java.util.UUID> ids) {
        if (ids.isEmpty()) return List.of();
        return repository.findByIdsForUpdate(ids.stream().distinct().sorted().toList()).stream().map(this::toDomain).toList();
    }
    @Override public boolean existsByEquipmentCode(String code) { return repository.existsByEquipmentCode(code); }
    private EquipmentItem toDomain(EquipmentItemEntity entity) {
        return new EquipmentItem(entity.getId(), entity.getEquipmentCode(), entity.getEquipmentType(), entity.getCapabilities(), entity.isActive(), entity.getCreatedAt());
    }
}
