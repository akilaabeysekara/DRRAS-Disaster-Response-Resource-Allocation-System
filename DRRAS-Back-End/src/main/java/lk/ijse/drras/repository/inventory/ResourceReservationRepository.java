package lk.ijse.drras.repository.inventory;

import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.enums.inventory.ReservationStatus;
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
public interface ResourceReservationRepository extends JpaRepository<ResourceReservation, UUID> {

    @Query("select r.inventory.id from ResourceReservation r where r.id = :id")
    Optional<UUID> findInventoryIdById(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ResourceReservation r where r.id = :id")
    Optional<ResourceReservation> findByIdForUpdate(@Param("id") UUID id);

    boolean existsByVictimRequest_IdAndStatus(UUID victimRequestId, ReservationStatus status);

    List<ResourceReservation> findByVictimRequest_IdAndStatusIn(
            UUID victimRequestId,
            Collection<ReservationStatus> statuses);

    boolean existsByInventory_Id(UUID inventoryId);
}
