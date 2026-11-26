package lk.ijse.drras.repository;

import lk.ijse.drras.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {
    List<Alert> findByActiveTrue();

    boolean existsByDisasterEvent_Id(UUID disasterEventId);
}