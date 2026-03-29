package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.rescue.RescuedVictimCondition;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MissionVictim extends BaseEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueMission rescueMission;

    @ManyToOne(fetch = FetchType.LAZY)
    private VictimRequest victimRequest;

    @Enumerated(EnumType.STRING)
    private RescuedVictimCondition rescueStatus;

    private String notes;
}
