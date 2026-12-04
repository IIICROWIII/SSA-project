package edu.istinye.surgiflow.cases.infrastructure.persistence;

import java.util.UUID;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataSurgeryCaseRepository extends JpaRepository<SurgeryCaseEntity, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select surgeryCase from SurgeryCaseEntity surgeryCase where surgeryCase.id = :id")
    Optional<SurgeryCaseEntity> findByIdForUpdate(@Param("id") UUID id);
}
