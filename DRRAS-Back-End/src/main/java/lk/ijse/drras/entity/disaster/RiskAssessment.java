package lk.ijse.drras.entity.disaster;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RiskAssessment extends BaseEntity {

    @Id
    private String id;

    // Disaster being evaluated
    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    // Location where risk is calculated
    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    // Calculated score
    private Double riskScore;

    // Severity classification
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    // Data used in calculation
    private Integer affectedPopulation;

    private Integer victimRequests;

    private Integer availableResources;

    // Optional notes or explanation
    private String assessmentNotes;
}