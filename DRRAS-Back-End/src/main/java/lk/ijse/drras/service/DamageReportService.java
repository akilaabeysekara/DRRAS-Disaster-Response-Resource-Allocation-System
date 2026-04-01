package lk.ijse.drras.service;

import lk.ijse.drras.dto.DamageReportDTO;

import java.util.List;

public interface DamageReportService {

    DamageReportDTO createDamageReport(DamageReportDTO dto);

    DamageReportDTO updateDamageReport(String id, DamageReportDTO dto);

    DamageReportDTO getDamageReportById(String id);

    List<DamageReportDTO> getAllDamageReports();

    void deleteDamageReport(String id);
}