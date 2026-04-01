package lk.ijse.drras.entity.resource;

import jakarta.persistence.*;
import lk.ijse.drras.entity.aid.ReliefCenter;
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
public class ResourceRequest extends BaseEntity {

    @Id
    private String id;

    private Integer requestedQuantity;

    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    private Resource resource;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterZone disasterZone;

    @ManyToOne(fetch = FetchType.LAZY)
    private OperationTask operationTask;

    @OneToMany(mappedBy = "resourceRequest", fetch = FetchType.LAZY)
    private List<ResourceAllocation> allocations;
}