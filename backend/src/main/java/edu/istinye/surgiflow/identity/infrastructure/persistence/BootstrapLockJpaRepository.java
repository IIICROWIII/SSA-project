package edu.istinye.surgiflow.identity.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BootstrapLockJpaRepository extends JpaRepository<BootstrapLockEntity, Short> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select lock from BootstrapLockEntity lock where lock.id = :id")
    Optional<BootstrapLockEntity> findByIdForUpdate(@Param("id") Short id);
}
