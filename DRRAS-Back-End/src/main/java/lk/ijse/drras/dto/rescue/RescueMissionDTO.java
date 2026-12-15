package lk.ijse.drras.dto.rescue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RescueMissionDTO {

    private String id;

    @NotNull(message = "Rescue status is required")
    private RescueStatus status;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    @NotBlank(message = "Victim request ID is required")
    private String victimRequestId;

    private List<String> reservationIds = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}