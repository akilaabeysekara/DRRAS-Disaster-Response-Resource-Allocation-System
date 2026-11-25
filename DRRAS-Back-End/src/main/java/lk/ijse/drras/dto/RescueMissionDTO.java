package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.RescueStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RescueMissionDTO {

    @NotNull(message = "Rescue status is required")
    private RescueStatus status;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    @NotBlank(message = "Victim request ID is required")
    private String victimRequestId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}