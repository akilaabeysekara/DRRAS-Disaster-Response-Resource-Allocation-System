package lk.ijse.drras.service;

import lk.ijse.drras.dto.DamageReportDTO;

import java.util.List;
import java.util.UUID;

public interface DamageReportService {

    DamageReportDTO createDamageReport(DamageReportDTO dto);

    DamageReportDTO updateDamageReport(UUID id, DamageReportDTO dto);

    DamageReportDTO getDamageReportById(UUID id);

    List<DamageReportDTO> getAllDamageReports();

    void deleteDamageReport(UUID id);
}