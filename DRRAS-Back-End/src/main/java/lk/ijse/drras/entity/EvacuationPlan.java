package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class EvacuationPlan extends BaseEntity {

    @Id
    private String id; // EVP00001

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