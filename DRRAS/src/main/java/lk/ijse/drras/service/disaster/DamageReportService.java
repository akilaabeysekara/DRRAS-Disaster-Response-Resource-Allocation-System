package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.damagereport.*;

import java.util.List;

public interface DamageReportService {

    //Create damage report
    DamageReportResponseDTO createDamageReport(DamageReportCreateDTO dto);

    //Update damage report
    DamageReportResponseDTO updateDamageReport(String id, DamageReportUpdateDTO dto);

    //Get damage report by id
    DamageReportResponseDTO getDamageReport(String id);

    //Get all damage reports
    List<DamageReportResponseDTO> getAllDamageReports();

    //Delete damage report
    void deleteDamageReport(String id);
}