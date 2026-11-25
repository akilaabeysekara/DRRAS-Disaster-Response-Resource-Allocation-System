package lk.ijse.drras.repository;

import lk.ijse.drras.entity.RescueTeam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RescueTeamRepository extends JpaRepository<RescueTeam, UUID> {
}