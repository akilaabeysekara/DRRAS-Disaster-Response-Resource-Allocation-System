package lk.ijse.drras.entity.disaster;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.geo.GeoLocation;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.disaster.VulnerabilityLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Getter
@Setter
public class DisasterZone extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String zoneName;

    @PositiveOrZero
    private Integer affectedPopulation;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private VulnerabilityLevel vulnerabilityLevel;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private GeoLocation location;

    /** Optional GeoJSON polygon. Validation is added in Phase 3. Null preserves a pin-only zone. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "boundary_geojson", columnDefinition = "json")
    private String boundaryGeoJson;
}