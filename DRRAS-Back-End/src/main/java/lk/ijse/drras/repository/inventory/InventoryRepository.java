package lk.ijse.drras.repository.inventory;

import lk.ijse.drras.entity.inventory.Inventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    Page<Inventory> findByResource_Id(UUID resourceId, Pageable pageable);

    boolean existsByResource_Id(UUID resourceId);

    long countByLocation_Id(UUID locationId);

    @Query("""
            select i from Inventory i
            where i.quantityAvailable - coalesce(i.quantityReserved, 0) <= :threshold
            order by i.id asc
            """)
    List<Inventory> findWithFreeStockAtMost(@Param("threshold") int threshold);

    @Query("""
            select i from Inventory i
            where i.quantityAvailable - coalesce(i.quantityReserved, 0) <= :threshold
            """)
    Page<Inventory> pageWithFreeStockAtMost(@Param("threshold") int threshold, Pageable pageable);

    @Query("""
            select i from Inventory i
            join i.location location
            where (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
              and (:minLat is null or (
                    location.latitude >= :minLat and location.latitude <= :maxLat
                    and location.longitude >= :minLng and location.longitude <= :maxLng))
            order by i.id asc
            """)
    List<Inventory> findLocatedCandidates(
            @Param("district") String district,
            @Param("province") String province,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}