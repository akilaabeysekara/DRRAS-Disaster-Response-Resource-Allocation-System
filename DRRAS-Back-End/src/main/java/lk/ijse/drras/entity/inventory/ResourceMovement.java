package lk.ijse.drras.entity.inventory;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;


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
import lk.ijse.drras.enums.inventory.MovementType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class ResourceMovement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MovementType movementType;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer quantity;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer quantityAvailableAfter;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer quantityReservedAfter;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Inventory inventory;

    @ManyToOne
    @JoinColumn
    private VictimRequest victimRequest;

    @ManyToOne
    @JoinColumn
    private ResourceReservation reservation;

    @ManyToOne
    @JoinColumn(name = "actor_id")
    private User actor;

    @Column(length = 500)
    private String reason;

    private UUID transferId;
}
