package lk.ijse.drras.dto.rescue.rescueupdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.RescueUpdateType;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueUpdateCreateDTO {

    @NotBlank(message = "Update message is required")
    @Size(max = 500, message = "Update message cannot exceed 500 characters")
    private String updateMessage;

    @NotNull(message = "Update type is required")
    private RescueUpdateType updateType;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    @NotBlank(message = "Rescue Mission ID is required")
    private String rescueMissionId;
}