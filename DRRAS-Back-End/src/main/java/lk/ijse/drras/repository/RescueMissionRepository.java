package lk.ijse.drras.repository;

import lk.ijse.drras.entity.RescueMission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RescueMissionRepository extends JpaRepository<RescueMission, UUID> {
}