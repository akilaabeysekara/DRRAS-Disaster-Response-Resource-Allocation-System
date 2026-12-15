package lk.ijse.drras.dto.disaster;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.disaster.AlertSeverity;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertDTO {

    private String id;

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must not exceed 100 characters")
    private String title;

    @NotBlank(message = "Message is required")
    private String message;

    @NotNull(message = "Severity is required")
    private AlertSeverity severity;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    @NotNull(message = "Active status is required")
    private Boolean active;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}