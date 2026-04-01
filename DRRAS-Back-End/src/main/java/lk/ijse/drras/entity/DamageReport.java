package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.DamageType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DamageReport extends BaseEntity {

    @Id
    @NotBlank
    @Column(nullable = false, unique = true)
    private String id;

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