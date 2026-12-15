package lk.ijse.drras.entity.victim;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.geo.LocationAccuracy;
import lk.ijse.drras.enums.geo.LocationChangeKind;
import lk.ijse.drras.enums.geo.LocationSource;
import lk.ijse.drras.enums.victim.VictimRequestEventType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class VictimRequestEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VictimRequestEventType eventType;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String message;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private VictimRequest victimRequest;

    /**
     * Null for a public registration. Staff registration and staff corrections store the officer.
     * {@code STAFF_CORRECTION} rows are also rejected by the database when this is null.
     */
    @ManyToOne
    @JoinColumn(name = "actor_id", nullable = true)
    private User actor;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LocationChangeKind changeKind;

    private Double previousLatitude;

    private Double previousLongitude;

    private Double newLatitude;

    private Double newLongitude;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LocationAccuracy previousAccuracy;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LocationAccuracy newAccuracy;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private LocationSource captureSource;

    @Column(length = 255)
    private String reason;
}
