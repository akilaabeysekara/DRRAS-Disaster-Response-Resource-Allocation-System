package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DamageReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface DamageReportRepository extends JpaRepository<DamageReport, UUID> {

    boolean existsByDisasterEvent_Id(UUID disasterEventId);
}