package lk.ijse.drras.entity.disaster;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.geo.GeoLocation;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.disaster.DisasterSeverity;
import lk.ijse.drras.enums.disaster.DisasterStatus;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class DisasterEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EmergencyType disasterType;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private DisasterSeverity severity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DisasterStatus status;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private GeoLocation location;
}