package lk.ijse.drras.entity;

import jakarta.persistence.*;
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