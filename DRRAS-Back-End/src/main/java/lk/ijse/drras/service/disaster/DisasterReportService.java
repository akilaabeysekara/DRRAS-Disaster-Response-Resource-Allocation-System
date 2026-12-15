package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.DisasterAssistanceReportDTO;

import java.util.UUID;

public interface DisasterReportService {

    DisasterAssistanceReportDTO report(UUID disasterEventId);
}
