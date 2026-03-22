package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lk.ijse.drras.enums.RescueUpdateType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RescueUpdate extends BaseEntity {

    @Id
    private String id;

    private String updateMessage;

    @Enumerated(EnumType.STRING)
    private RescueUpdateType updateType;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    private RescueMission rescueMission;
}