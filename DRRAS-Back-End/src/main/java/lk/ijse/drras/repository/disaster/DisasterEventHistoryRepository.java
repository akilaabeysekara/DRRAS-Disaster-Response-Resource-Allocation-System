package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DisasterEventHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DisasterEventHistoryRepository extends JpaRepository<DisasterEventHistory, UUID> {

    List<DisasterEventHistory> findByDisasterEvent_IdOrderByCreatedAtAscIdAsc(UUID disasterEventId);

    boolean existsByDisasterEvent_Id(UUID disasterEventId);
}
