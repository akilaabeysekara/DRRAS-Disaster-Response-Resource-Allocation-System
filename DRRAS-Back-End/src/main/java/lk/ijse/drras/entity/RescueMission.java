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
public class RescueMission extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private RescueStatus status;

    private String vehicleUsed;

    private String notes;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private VictimRequest victimRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @OneToMany(mappedBy = "rescueMission", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<RescueUpdate> updates;
}