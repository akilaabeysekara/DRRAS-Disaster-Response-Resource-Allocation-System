package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DisasterZone;
import lk.ijse.drras.enums.DisasterStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DisasterZoneRepository extends JpaRepository<DisasterZone, UUID> {

    List<DisasterZone> findByDisasterEvent_StatusIn(Collection<DisasterStatus> statuses);

    boolean existsByDisasterEvent_Id(UUID disasterEventId);

    long countByLocation_Id(UUID locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select z from DisasterZone z where z.id = :id")
    Optional<DisasterZone> findByIdForUpdate(@Param("id") UUID id);
}
