package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.enums.rescue.VictimCondition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class VictimRescueRecord extends BaseEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueMission rescueMission;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipient recipient;

    @Enumerated(EnumType.STRING)
    private VictimCondition rescuedCondition; // INJURED, STABLE, CRITICAL

    private Boolean evacuated;

    private LocalDateTime rescuedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Shelter shelter;
}