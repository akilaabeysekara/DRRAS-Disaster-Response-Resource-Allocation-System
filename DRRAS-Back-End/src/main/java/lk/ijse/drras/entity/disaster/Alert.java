package lk.ijse.drras.entity.disaster;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.enums.disaster.AlertSeverity;
import lk.ijse.drras.enums.disaster.EmergencyType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Alert extends BaseEntity {

    @Id
    private String id;

    // Short alert headline
    private String title;

    // Type of emergency
    @Enumerated(EnumType.STRING)
    private EmergencyType alertType;

    // Detailed alert message
    @Column(columnDefinition = "TEXT")
    private String message;

    // Alert severity level
    @Enumerated(EnumType.STRING)
    private AlertSeverity severity;

    // Disaster this alert belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;

    // Optional zone-specific alert
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = true)
    private DisasterZone disasterZone;

    // Optional specific location
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = true)
    private GeoLocation location;

    // Human readable target area
    private String targetArea;

    // Whether alert is visible to public
    @Column(nullable = false)
    private Boolean publicAlert;

    // Whether alert is currently active
    @Column(nullable = false)
    private Boolean active;

    // User who issued the alert
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User issuedBy;

    // Alert issue time
    private LocalDateTime issuedAt;

    // Alert expiration time
    private LocalDateTime expiresAt;
}