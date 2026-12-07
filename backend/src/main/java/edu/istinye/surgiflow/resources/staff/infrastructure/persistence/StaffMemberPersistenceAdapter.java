package edu.istinye.surgiflow.resources.staff.infrastructure.persistence;

import edu.istinye.surgiflow.resources.staff.application.StaffMemberRepository;
import edu.istinye.surgiflow.resources.staff.domain.StaffMember;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class StaffMemberPersistenceAdapter implements StaffMemberRepository {
    private final SpringDataStaffMemberRepository repository;
    public StaffMemberPersistenceAdapter(SpringDataStaffMemberRepository repository) { this.repository = repository; }
    @Override public StaffMember save(StaffMember member) {
        return toDomain(repository.save(new StaffMemberEntity(member.id(), member.staffCode(), member.role(), member.capabilities(), member.active(), member.createdAt())));
    }
    @Override public List<StaffMember> findAll() { return repository.findAllByOrderByStaffCodeAsc().stream().map(this::toDomain).toList(); }
    @Override public List<StaffMember> findByIdsForUpdate(List<java.util.UUID> ids) {
        if (ids.isEmpty()) return List.of();
        return repository.findByIdsForUpdate(ids.stream().distinct().sorted().toList()).stream().map(this::toDomain).toList();
    }
    @Override public boolean existsByStaffCode(String code) { return repository.existsByStaffCode(code); }
    private StaffMember toDomain(StaffMemberEntity entity) {
        return new StaffMember(entity.getId(), entity.getStaffCode(), entity.getRole(), entity.getCapabilities(), entity.isActive(), entity.getCreatedAt());
    }
}
