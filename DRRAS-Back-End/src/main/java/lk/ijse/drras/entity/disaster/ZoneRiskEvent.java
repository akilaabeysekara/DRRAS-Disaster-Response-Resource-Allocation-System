package lk.ijse.drras.entity.disaster;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.user.User;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.disaster.RiskLevel;
import lk.ijse.drras.enums.disaster.ZoneRiskSource;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Reserved for Phase 4 risk history. Rows are append-only and always name the officer.
 */
@Entity
@Getter
@Setter
public class ZoneRiskEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RiskLevel previousLevel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel newLevel;

    private Double calculatedScore;

    private Double overrideScore;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ZoneRiskSource source;

    @Column(length = 500)
    private String reason;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "disaster_zone_id", nullable = false)
    private DisasterZone disasterZone;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;
}
