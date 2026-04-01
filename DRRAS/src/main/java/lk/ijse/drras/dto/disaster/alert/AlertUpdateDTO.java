package lk.ijse.drras.dto.disaster.alert;

import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.disaster.AlertSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AlertUpdateDTO {

    @Size(max = 150)
    private String title;

    private EmergencyType alertType;

    private String message;

    private AlertSeverity severity;

    private String disasterZoneId;

    private String locationId;

    @Size(max = 200)
    private String targetArea;

    private Boolean publicAlert;

    private Boolean active;

    private LocalDateTime expiresAt;

}