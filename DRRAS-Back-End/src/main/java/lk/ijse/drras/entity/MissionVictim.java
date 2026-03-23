package lk.ijse.drras.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MissionVictim extends BaseEntity {

    @Id
    private String id; // MV00001

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueMission rescueMission;

    @ManyToOne(fetch = FetchType.LAZY)
    private VictimRequest victimRequest;

    private String rescueStatus;

    private String notes;
}
