package lk.ijse.drras.dto.disaster.damagereport;

import lk.ijse.drras.enums.disaster.DamageType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DamageReportResponseDTO {

    private String id;

    private DamageType damageType;

    private String description;

    private Integer affectedStructures;

    private Double estimatedCostLkr;

    private String disasterEventId;

    private String disasterZoneId;

    private String locationId;

    private String reportedById;

    private String operationTaskId;

    private String createdAt;

    private String updatedAt;
}