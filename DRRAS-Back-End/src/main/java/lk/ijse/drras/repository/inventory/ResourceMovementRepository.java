package lk.ijse.drras.repository.inventory;

import lk.ijse.drras.entity.inventory.ResourceMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResourceMovementRepository extends JpaRepository<ResourceMovement, UUID> {

    List<ResourceMovement> findByInventory_IdOrderByCreatedAtAscIdAsc(UUID inventoryId);

    Page<ResourceMovement> findByInventory_Id(UUID inventoryId, Pageable pageable);

    List<ResourceMovement> findByReservation_IdOrderByCreatedAtAscIdAsc(UUID reservationId);

    List<ResourceMovement> findByTransferIdOrderByCreatedAtAscIdAsc(UUID transferId);

    boolean existsByInventory_Id(UUID inventoryId);
}
