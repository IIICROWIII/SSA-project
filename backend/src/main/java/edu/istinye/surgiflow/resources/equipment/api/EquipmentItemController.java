package edu.istinye.surgiflow.resources.equipment.api;

import edu.istinye.surgiflow.resources.equipment.application.ListEquipmentItemsUseCase;
import edu.istinye.surgiflow.resources.equipment.application.RegisterEquipmentItemUseCase;
import edu.istinye.surgiflow.resources.equipment.domain.EquipmentItem;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/equipment-items")
public class EquipmentItemController {
    private final RegisterEquipmentItemUseCase register;
    private final ListEquipmentItemsUseCase list;
    public EquipmentItemController(RegisterEquipmentItemUseCase register, ListEquipmentItemsUseCase list) { this.register = register; this.list = list; }
    @PostMapping public ResponseEntity<EquipmentItemResponse> register(@Valid @RequestBody RegisterEquipmentItemRequest request) {
        EquipmentItem value = register.register(request.equipmentCode(), request.equipmentType(), request.capabilities());
        return ResponseEntity.created(URI.create("/api/v1/equipment-items/" + value.id())).body(EquipmentItemResponse.from(value));
    }
    @GetMapping public List<EquipmentItemResponse> list() { return list.list().stream().map(EquipmentItemResponse::from).toList(); }
}
