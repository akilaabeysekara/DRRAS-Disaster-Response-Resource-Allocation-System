package lk.ijse.drras.dto.disaster.disasterreport;

import lk.ijse.drras.enums.disaster.DisasterReportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterReportResponseDTO {

    private String id;

    private String reportTitle;

    private DisasterReportType reportType;

    private String reportContent;

    private LocalDateTime reportDate;

    private String disasterEventId;

    private String createdByUserId;

}