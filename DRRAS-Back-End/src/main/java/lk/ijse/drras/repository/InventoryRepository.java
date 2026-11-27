package lk.ijse.drras.repository;

import lk.ijse.drras.entity.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Inventory i where i.id = :id")
    Optional<Inventory> findByIdForUpdate(@Param("id") UUID id);

    List<Inventory> findByResource_IdOrderByIdAsc(UUID resourceId);

    boolean existsByResource_Id(UUID resourceId);

    long countByLocation_Id(UUID locationId);

    @Query("""
            select i from Inventory i
            where i.quantityAvailable - coalesce(i.quantityReserved, 0) <= :threshold
            order by i.id asc
            """)
    List<Inventory> findWithFreeStockAtMost(@Param("threshold") int threshold);
}