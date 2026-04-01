package lk.ijse.drras.dto.disaster.alert;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.disaster.AlertSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AlertCreateDTO {

    @NotBlank(message = "Title is required")
    @Size(max = 150, message = "Title cannot exceed 150 characters")
    private String title;

    @NotNull(message = "Alert type is required")
    private EmergencyType alertType;

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Severity is required")
    private AlertSeverity severity;

    @NotBlank(message = "Disaster event ID is required")
    private String disasterEventId;

    private String disasterZoneId;

    private String locationId;

    @Size(max = 200)
    private String targetArea;

    @NotNull(message = "Public alert flag is required")
    private Boolean publicAlert;

    @NotNull(message = "Active flag is required")
    private Boolean active;

    @NotBlank(message = "Issuer user ID is required")
    private String issuedByUserId;

    private LocalDateTime issuedAt;

    private LocalDateTime expiresAt;

}