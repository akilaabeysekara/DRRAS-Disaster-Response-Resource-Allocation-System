package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DisasterEvent;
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
public interface DisasterEventRepository extends JpaRepository<DisasterEvent, UUID> {

    List<DisasterEvent> findByStatusInOrderByStartTimeDescIdAsc(Collection<DisasterStatus> statuses);

    long countByLocation_Id(UUID locationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DisasterEvent d where d.id = :id")
    Optional<DisasterEvent> findByIdForUpdate(@Param("id") UUID id);
}
