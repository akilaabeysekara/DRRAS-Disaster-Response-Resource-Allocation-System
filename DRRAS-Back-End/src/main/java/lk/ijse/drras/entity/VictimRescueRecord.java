package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.VictimCondition;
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
    private VictimCondition condition; // INJURED, STABLE, CRITICAL

    private Boolean evacuatedToShelter;

    private LocalDateTime rescuedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Shelter shelter;
}
