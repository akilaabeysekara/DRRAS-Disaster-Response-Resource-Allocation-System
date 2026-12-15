package lk.ijse.drras.dto.rescue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.TeamType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RescueTeamDTO {

    private String id;

    @NotBlank(message = "Team name is required")
    @Size(max = 100, message = "Team name cannot exceed 100 characters")
    private String teamName;

    @NotBlank(message = "Organization is required")
    @Size(max = 100, message = "Organization cannot exceed 100 characters")
    private String organization;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^\\+?[0-9]{10}$",
            message = "Invalid phone number format"
    )
    private String phone;

    @NotNull(message = "Team type is required")
    private TeamType teamType;

    private Boolean available;

    @Positive(message = "Capacity must be positive")
    private Integer capacity;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}