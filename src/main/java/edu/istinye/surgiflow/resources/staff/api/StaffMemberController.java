package edu.istinye.surgiflow.resources.staff.api;

import edu.istinye.surgiflow.resources.staff.application.ListStaffMembersUseCase;
import edu.istinye.surgiflow.resources.staff.application.RegisterStaffMemberUseCase;
import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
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
@RequestMapping("/api/v1/staff-members")
public class StaffMemberController {
    private final RegisterStaffMemberUseCase register;
    private final ListStaffMembersUseCase list;
    public StaffMemberController(RegisterStaffMemberUseCase register, ListStaffMembersUseCase list) { this.register = register; this.list = list; }
    @PostMapping public ResponseEntity<StaffMemberResponse> register(@Valid @RequestBody RegisterStaffMemberRequest request) {
        StaffMember value = register.register(request.staffCode(), request.role(), request.capabilities());
        return ResponseEntity.created(URI.create("/api/v1/staff-members/" + value.id())).body(StaffMemberResponse.from(value));
    }
    @GetMapping public List<StaffMemberResponse> list() { return list.list().stream().map(StaffMemberResponse::from).toList(); }
}
