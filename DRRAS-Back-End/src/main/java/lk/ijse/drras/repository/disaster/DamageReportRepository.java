package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DamageReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface DamageReportRepository extends JpaRepository<DamageReport, UUID> {

    boolean existsByDisasterEvent_Id(UUID disasterEventId);
}