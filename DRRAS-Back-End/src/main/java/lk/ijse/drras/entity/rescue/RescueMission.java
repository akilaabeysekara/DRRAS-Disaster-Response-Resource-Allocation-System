package lk.ijse.drras.entity.rescue;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.inventory.ResourceReservation;
import lk.ijse.drras.entity.victim.VictimRequest;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
public class RescueMission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RescueStatus status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private RescueTeam rescueTeam;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private VictimRequest victimRequest;

    @ManyToMany
    @JoinTable(
            name = "rescue_mission_reservation",
            joinColumns = @JoinColumn(name = "rescue_mission_id"),
            inverseJoinColumns = @JoinColumn(name = "reservation_id")
    )
    private Set<ResourceReservation> reservations = new HashSet<>();
}