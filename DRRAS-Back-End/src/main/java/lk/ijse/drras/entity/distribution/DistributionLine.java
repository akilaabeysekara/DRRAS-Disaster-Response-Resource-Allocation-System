package lk.ijse.drras.entity.distribution;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.inventory.ResourceReservation;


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
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lk.ijse.drras.enums.distribution.HandoverReason;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class DistributionLine extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer plannedQuantity;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer deliveredQuantity;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer returnedQuantity;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer writtenOffQuantity;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HandoverReason reason;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private AidDistribution distribution;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private ResourceReservation reservation;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Resource resource;
}
