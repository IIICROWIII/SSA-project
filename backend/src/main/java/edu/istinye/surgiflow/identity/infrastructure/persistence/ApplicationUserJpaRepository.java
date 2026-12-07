package edu.istinye.surgiflow.identity.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationUserJpaRepository extends JpaRepository<ApplicationUserEntity, UUID> {
    Optional<ApplicationUserEntity> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<ApplicationUserEntity> findAllByActiveTrueOrderByDisplayNameAsc();
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from ApplicationUserEntity u where u.id = :id")
    Optional<ApplicationUserEntity> findByIdForUpdate(@Param("id") UUID id);
}
