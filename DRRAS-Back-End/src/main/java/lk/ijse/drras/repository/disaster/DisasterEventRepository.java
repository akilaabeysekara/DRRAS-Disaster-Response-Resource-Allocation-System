package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DisasterEvent;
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
public interface DisasterEventRepository extends JpaRepository<DisasterEvent, UUID> {

    List<DisasterEvent> findByStatusInOrderByStartTimeDescIdAsc(Collection<DisasterStatus> statuses);

    Page<DisasterEvent> findByStatusIn(Collection<DisasterStatus> statuses, Pageable pageable);

    long countByLocation_Id(UUID locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DisasterEvent d where d.id = :id")
    Optional<DisasterEvent> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select d from DisasterEvent d
            join d.location location
            where (:disasterId is null or d.id = :disasterId)
              and (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
              and (:status is null or d.status = :status)
              and (:minLat is null or (
                    location.latitude >= :minLat and location.latitude <= :maxLat
                    and location.longitude >= :minLng and location.longitude <= :maxLng))
            order by d.startTime desc, d.id asc
            """)
    List<DisasterEvent> findMapCandidates(
            @Param("disasterId") UUID disasterId,
            @Param("district") String district,
            @Param("province") String province,
            @Param("status") DisasterStatus status,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}
