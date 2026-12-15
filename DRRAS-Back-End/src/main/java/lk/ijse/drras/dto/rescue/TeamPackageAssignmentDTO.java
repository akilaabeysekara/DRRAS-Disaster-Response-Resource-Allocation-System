package lk.ijse.drras.dto.rescue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.TeamPackageStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TeamPackageAssignmentDTO {

    private String id;

    @NotNull(message = "Package count is required")
    @Positive(message = "Package count must be positive")
    private Integer packageCount;

    private TeamPackageStatus status;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;

    @NotBlank(message = "Aid package ID is required")
    private String aidPackageId;

    private String packageName;
    private String packageType;
    private String packageDescription;

    @NotBlank(message = "Rescue team ID is required")
    private String rescueTeamId;

    private String teamName;
    private String organization;
    private String phone;
    private String teamType;
    private Integer capacity;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
