package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.DamageReportDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DamageReportService {

    DamageReportDTO createDamageReport(DamageReportDTO dto);

    DamageReportDTO updateDamageReport(UUID id, DamageReportDTO dto);

    DamageReportDTO getDamageReportById(UUID id);

    List<DamageReportDTO> getAllDamageReports();

    PageResponse<DamageReportDTO> pageDamageReports(Pageable pageable);

    void deleteDamageReport(UUID id);
}