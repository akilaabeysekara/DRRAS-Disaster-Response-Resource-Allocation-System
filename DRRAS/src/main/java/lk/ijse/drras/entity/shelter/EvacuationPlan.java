package lk.ijse.drras.entity.shelter;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class EvacuationPlan extends BaseEntity {

    @Id
    private String id;

    private String planName;

    private String evacuationStrategy;

    private Integer estimatedPeople;

    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterZone disasterZone;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @OneToMany(mappedBy = "evacuationPlan", fetch = FetchType.LAZY)
    private List<Shelter> shelters;

    @ManyToOne(fetch = FetchType.LAZY)
    private OperationTask operationTask;
}