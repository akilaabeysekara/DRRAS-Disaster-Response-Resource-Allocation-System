package lk.ijse.drras.repository;

import lk.ijse.drras.entity.RescueUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RescueUpdateRepository extends JpaRepository<RescueUpdate, UUID> {
}