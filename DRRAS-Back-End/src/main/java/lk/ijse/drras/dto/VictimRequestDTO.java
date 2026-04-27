package lk.ijse.drras.dto;

import jakarta.validation.constraints.*;
import lk.ijse.drras.enums.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class VictimRequestDTO {

    private String id;

    @NotNull(message = "Emergency type is required")
    private EmergencyType emergencyType;

    @NotNull(message = "Assistance type is required")
    private AssistanceType assistanceType;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Number of people is required")
    @Positive(message = "Number of people must be positive")
    private Integer numberOfPeople;

    @NotNull(message = "Victim condition is required")
    private VictimCondition condition;

    @NotBlank(message = "Contact name is required")
    @Size(max = 50, message = "Contact name must not exceed 50 characters")
    private String contactName;

    @NotBlank(message = "Contact phone is required")
    @Pattern(regexp = "^\\+?[0-9]{10}$", message = "Invalid phone number format")
    private String contactNumber;

    private Double severityScore;

    @NotNull(message = "Priority level is required")
    private PriorityLevel priorityLevel;

    @NotNull(message = "Request status is required")
    private RequestStatus status;

    @NotNull(message = "Disaster event is required")
    private String disasterEventId;

    @NotNull(message = "Location is required")
    private String locationId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}