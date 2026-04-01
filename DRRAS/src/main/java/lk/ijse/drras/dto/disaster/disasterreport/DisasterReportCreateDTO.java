package lk.ijse.drras.dto.disaster.disasterreport;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.disaster.DisasterReportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DisasterReportCreateDTO {

    @NotBlank(message = "Report title is required")
    @Size(max = 150, message = "Report title cannot exceed 150 characters")
    private String reportTitle;

    @NotNull(message = "Report type is required")
    private DisasterReportType reportType;

    @NotBlank(message = "Report content is required")
    private String reportContent;

    @NotNull(message = "Report date is required")
    private LocalDateTime reportDate;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    @NotBlank(message = "Created by user ID is required")
    private String createdByUserId;

}