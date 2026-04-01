package lk.ijse.drras.dto.rescue.rescueupdate;

import lk.ijse.drras.enums.rescue.RescueUpdateType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RescueUpdateResponseDTO {

    private String id;

    private String updateMessage;

    private RescueUpdateType updateType;

    private String locationId;

    private String rescueMissionId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}