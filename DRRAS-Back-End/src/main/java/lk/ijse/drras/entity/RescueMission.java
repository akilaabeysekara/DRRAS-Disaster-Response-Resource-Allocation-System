package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.RescueStatus;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RescueMission extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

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
}