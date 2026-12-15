package lk.ijse.drras.entity.geo;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.user.User;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class GeoLocationEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Column(nullable = false)
    private Double previousLatitude;

    @NotNull
    @Column(nullable = false)
    private Double previousLongitude;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String previousAddress;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String previousDistrict;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String previousProvince;

    @NotNull
    @Column(nullable = false)
    private Double newLatitude;

    @NotNull
    @Column(nullable = false)
    private Double newLongitude;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String newAddress;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String newDistrict;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String newProvince;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String reason;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "geo_location_id", nullable = false)
    private GeoLocation geoLocation;

    /** Catalogue edits are staff-only, so the officer is always stored. */
    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;
}
