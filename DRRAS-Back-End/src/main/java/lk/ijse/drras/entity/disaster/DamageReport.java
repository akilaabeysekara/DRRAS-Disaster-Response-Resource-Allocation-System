package lk.ijse.drras.entity.disaster;
import lk.ijse.drras.entity.BaseEntity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.disaster.DamageType;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class DamageReport extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DamageType damageType;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private String affectedFacilities;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Double estimatedCost;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;
}