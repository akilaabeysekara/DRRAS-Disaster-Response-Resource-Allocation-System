package lk.ijse.drras.service;

import lk.ijse.drras.dto.DisasterAssistanceReportDTO;

import java.util.UUID;

public interface DisasterReportService {

    DisasterAssistanceReportDTO report(UUID disasterEventId);
}
