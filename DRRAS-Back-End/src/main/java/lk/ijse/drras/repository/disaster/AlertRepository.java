package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRepository extends JpaRepository<Alert, UUID> {
    List<Alert> findByActiveTrue();

    Page<Alert> findByActiveTrue(Pageable pageable);

    boolean existsByDisasterEvent_Id(UUID disasterEventId);
}