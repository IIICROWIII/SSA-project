package edu.istinye.surgiflow.resources.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataOperatingRoomRepository extends JpaRepository<OperatingRoomEntity, UUID> {
    boolean existsByRoomCode(String roomCode);
    List<OperatingRoomEntity> findAllByOrderByRoomCodeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select room from OperatingRoomEntity room where room.id = :id")
    Optional<OperatingRoomEntity> findByIdForUpdate(@Param("id") UUID id);
}
