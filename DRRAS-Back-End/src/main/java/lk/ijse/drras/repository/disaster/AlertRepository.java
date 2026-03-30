package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, String> {

}