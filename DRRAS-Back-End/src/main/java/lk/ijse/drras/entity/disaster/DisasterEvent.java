package lk.ijse.drras.entity.disaster;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.operation.IncidentCommand;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(
        indexes = {
                @Index(name = "idx_disaster_active", columnList = "is_active")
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

    // Alerts
    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<Alert> alerts;

    // Weather data
    @OneToMany(mappedBy = "disasterEvent", fetch = FetchType.LAZY)
    private List<WeatherData> weatherData;

    @Column(nullable = false)
    private Boolean isActive;
}