package edu.istinye.surgiflow.resources.staff.application;

import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListStaffMembersUseCase {
    private final StaffMemberRepository repository;
    public ListStaffMembersUseCase(StaffMemberRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public List<StaffMember> list() { return repository.findAll(); }
}
