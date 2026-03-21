package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lk.ijse.drras.enums.RescueStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
public class Rescue extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rescueTeamName;

    @Enumerated(EnumType.STRING)
    private RescueStatus status;

    private String vehicleUsed;
    private String notes;

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Responder responder;

    @ManyToOne(fetch = FetchType.LAZY)
    private VictimRequest victimRequest;

    @OneToMany(mappedBy = "rescue", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RescueUpdate> updates;
}
