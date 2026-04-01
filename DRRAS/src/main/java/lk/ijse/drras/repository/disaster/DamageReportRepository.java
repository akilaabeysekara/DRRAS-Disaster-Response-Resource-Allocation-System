package lk.ijse.drras.repository.disaster;

import lk.ijse.drras.entity.disaster.DamageReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DamageReportRepository extends JpaRepository<DamageReport, String> {
}