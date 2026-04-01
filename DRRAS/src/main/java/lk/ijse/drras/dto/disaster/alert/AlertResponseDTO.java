package lk.ijse.drras.dto.disaster.alert;

import lk.ijse.drras.enums.disaster.AlertSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AlertResponseDTO {

    private String id;

    private String title;

    private EmergencyType alertType;

    private String message;

    private AlertSeverity severity;

    private String disasterEventId;

    private String disasterZoneId;

    private String locationId;

    private String targetArea;

    private Boolean publicAlert;

    private Boolean active;

    private String issuedByUserId;

    private String issuedAt;

    private String expiresAt;

    private String createdAt;

    private String updatedAt;

}