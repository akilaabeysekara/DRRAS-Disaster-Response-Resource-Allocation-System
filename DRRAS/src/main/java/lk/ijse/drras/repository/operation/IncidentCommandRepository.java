package lk.ijse.drras.repository.operation;

import lk.ijse.drras.entity.operation.IncidentCommand;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentCommandRepository extends JpaRepository<IncidentCommand, String> {
}