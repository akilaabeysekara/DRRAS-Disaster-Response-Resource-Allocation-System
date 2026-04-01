package lk.ijse.drras.entity.aid;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.person.Recipient;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AidDistribution extends BaseEntity {

    @Id
    private String id;

    private Integer packageCount;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipient recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    private AidPackage aidPackage;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;
}