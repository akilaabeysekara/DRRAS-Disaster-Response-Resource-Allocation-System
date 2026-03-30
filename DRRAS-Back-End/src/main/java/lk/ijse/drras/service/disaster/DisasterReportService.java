package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.disasterreport.*;

import java.util.List;

public interface DisasterReportService {

    //Create new disaster report
    DisasterReportResponseDTO createDisasterReport(DisasterReportCreateDTO dto);

    //Update disaster report
    DisasterReportResponseDTO updateDisasterReport(String id, DisasterReportUpdateDTO dto);

    //Get report by id
    DisasterReportResponseDTO getDisasterReportById(String id);

    //Get all reports
    List<DisasterReportResponseDTO> getAllDisasterReports();

    //Delete report
    void deleteDisasterReport(String id);
}