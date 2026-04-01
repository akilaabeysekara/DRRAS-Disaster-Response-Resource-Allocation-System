package lk.ijse.drras.dto.aid.aiddistribution;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AidDistributionInternalDTO {

    private String id;

    private Integer packageCount;

    private String locationId;

    private String recipientId;

    private String aidPackageId;

    private String rescueTeamId;

    private String reliefCenterId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}