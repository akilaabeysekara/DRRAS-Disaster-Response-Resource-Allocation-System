package lk.ijse.drras.repository;

import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.LocationAccuracy;
import lk.ijse.drras.enums.RequestStatus;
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
}