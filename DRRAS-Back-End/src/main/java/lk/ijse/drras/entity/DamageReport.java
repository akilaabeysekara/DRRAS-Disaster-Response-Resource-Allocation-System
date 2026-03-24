package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.DamageType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DamageReport extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private DamageType damageType;

    private String description;

    private Integer affectedStructures;

    private Double estimatedCostLkr;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterZone disasterZone;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam reportedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    private OperationTask operationTask;
}