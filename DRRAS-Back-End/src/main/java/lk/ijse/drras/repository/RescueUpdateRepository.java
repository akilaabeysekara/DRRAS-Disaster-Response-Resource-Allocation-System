package lk.ijse.drras.repository;

import lk.ijse.drras.entity.RescueUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RescueUpdateRepository extends JpaRepository<RescueUpdate, UUID> {

    List<RescueUpdate> findByRescueMission_IdOrderByCreatedAtAscIdAsc(UUID missionId);

    boolean existsByRescueMission_Id(UUID missionId);
}
