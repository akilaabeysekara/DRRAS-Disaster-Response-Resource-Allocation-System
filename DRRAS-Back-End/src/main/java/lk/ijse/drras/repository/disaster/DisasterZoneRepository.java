package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    @Query("""
            select z from DisasterZone z
            where z.disasterEvent.status in :statuses
            """)
    Page<DisasterZone> pageByDisasterEventStatusIn(
            @Param("statuses") Collection<DisasterStatus> statuses,
            Pageable pageable
    );

    boolean existsByDisasterEvent_Id(UUID disasterEventId);

    long countByLocation_Id(UUID locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select z from DisasterZone z where z.id = :id")
    Optional<DisasterZone> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select z from DisasterZone z
            join z.location location
            where (:zoneId is null or z.id = :zoneId)
              and (:disasterId is null or z.disasterEvent.id = :disasterId)
              and (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
              and (:minLat is null or (
                    location.latitude >= :minLat and location.latitude <= :maxLat
                    and location.longitude >= :minLng and location.longitude <= :maxLng))
            order by z.zoneName asc, z.id asc
            """)
    List<DisasterZone> findMapCandidates(
            @Param("zoneId") UUID zoneId,
            @Param("disasterId") UUID disasterId,
            @Param("district") String district,
            @Param("province") String province,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}
