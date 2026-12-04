package edu.istinye.surgiflow.resources.api;

import edu.istinye.surgiflow.resources.application.ListOperatingRoomsUseCase;
import edu.istinye.surgiflow.resources.equipment.application.ListEquipmentItemsUseCase;
import edu.istinye.surgiflow.resources.staff.application.ListStaffMembersUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/resources", "/api/v1/ui/resources"})
public class ResourceSummaryController {
    private final ListOperatingRoomsUseCase listRooms;
    private final ListStaffMembersUseCase listStaff;
    private final ListEquipmentItemsUseCase listEquipment;

    public ResourceSummaryController(ListOperatingRoomsUseCase listRooms,
                                     ListStaffMembersUseCase listStaff,
                                     ListEquipmentItemsUseCase listEquipment) {
        this.listRooms = listRooms;
        this.listStaff = listStaff;
        this.listEquipment = listEquipment;
    }

    @GetMapping
    public ResourceSummaryResponse getResources() {
        return ResourceSummaryResponse.from(listRooms.list(), listStaff.list(), listEquipment.list());
    }
}
