package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DamageReport extends BaseEntity {

    @Id
    private String id; // DMG00001

    private String damageType; // building, road, bridge

    private String description;

    private Integer affectedStructures;

    private Double estimatedCost;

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