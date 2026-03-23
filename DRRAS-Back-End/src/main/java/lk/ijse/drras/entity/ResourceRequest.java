package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class ResourceRequest extends BaseEntity {

    @Id
    private String id; // RRQ00001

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