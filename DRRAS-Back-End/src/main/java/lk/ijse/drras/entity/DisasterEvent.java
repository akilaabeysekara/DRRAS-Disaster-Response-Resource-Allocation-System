package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(
        indexes = {
                @Index(name = "idx_disaster_active", columnList = "active")
        }
)
public class DisasterEvent extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private EmergencyType disasterType;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Risk assessments generated for this disaster
    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<RiskAssessment> riskAssessments;

    // Incident commands
    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<IncidentCommand> incidentCommands;

    // Disaster reports
    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<DisasterReport> reports;

    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<Alert> alerts;

    @Column(nullable = false)
    private Boolean active;
}