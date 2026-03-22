package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.AllocationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class ResourceAllocation extends BaseEntity {

    @Id
    private String id;

    // Risk assessment that triggered the allocation
    @ManyToOne(fetch = FetchType.LAZY)
    private RiskAssessment riskAssessment;

    // Resource being allocated
    @ManyToOne(fetch = FetchType.LAZY)
    private Resource resource;

    // Rescue team receiving the resource
    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    // Relief center destination
    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;

    // Quantity allocated
    private Integer allocatedQuantity;

    // Allocation status
    @Enumerated(EnumType.STRING)
    private AllocationStatus status;

    // Deployment time
    private LocalDateTime allocatedAt;

    // Optional notes
    private String notes;
}