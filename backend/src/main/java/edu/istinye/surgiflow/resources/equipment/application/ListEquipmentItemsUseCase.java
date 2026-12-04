package edu.istinye.surgiflow.resources.equipment.application;

import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListEquipmentItemsUseCase {
    private final EquipmentItemRepository repository;
    public ListEquipmentItemsUseCase(EquipmentItemRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true) public List<EquipmentItem> list() { return repository.findAll(); }
}
