package lk.ijse.drras.repository.victim;

import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.victim.RequestStatus;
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
public interface VictimRequestRepository extends JpaRepository<VictimRequest, UUID> {

    List<VictimRequest> findByStatusIn(Collection<RequestStatus> statuses);

    List<VictimRequest> findByDisasterEvent_Id(UUID disasterEventId);

    List<VictimRequest> findByLocationAccuracyInAndLocationIsNotNull(Collection<LocationAccuracy> accuracies);

    boolean existsByDisasterEvent_Id(UUID disasterEventId);

    long countByLocation_Id(UUID locationId);

    @Query("select v.disasterEvent.id from VictimRequest v where v.id = :id")
    Optional<UUID> findDisasterIdById(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VictimRequest v where v.id = :id")
    Optional<VictimRequest> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select v from VictimRequest v
            join v.location location
            where v.locationAccuracy in (
                lk.ijse.drras.enums.geo.LocationAccuracy.EXACT,
                lk.ijse.drras.enums.geo.LocationAccuracy.APPROXIMATE)
              and (:disasterId is null or v.disasterEvent.id = :disasterId)
              and (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
              and (:status is null or v.status = :status)
              and (:minLat is null or (
                    location.latitude >= :minLat and location.latitude <= :maxLat
                    and location.longitude >= :minLng and location.longitude <= :maxLng))
            order by v.createdAt asc, v.id asc
            """)
    List<VictimRequest> findMapCandidates(
            @Param("disasterId") UUID disasterId,
            @Param("district") String district,
            @Param("province") String province,
            @Param("status") RequestStatus status,
            @Param("minLat") Double minLat,
            @Param("maxLat") Double maxLat,
            @Param("minLng") Double minLng,
            @Param("maxLng") Double maxLng
    );
}