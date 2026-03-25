package lk.ijse.drras.entity.shelter;

import jakarta.persistence.*;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.rescue.VictimRescueRecord;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Shelter extends BaseEntity {

    @Id
    private String id;

    private String shelterName;

    private Integer capacity;

    private Integer currentOccupancy;

    private String contactNumber;

    @Column(nullable = false)
    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    private EvacuationPlan evacuationPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;

    @OneToMany(mappedBy = "shelter", fetch = FetchType.LAZY)
    private List<ShelterResident> residents;

    @OneToMany(mappedBy = "shelter", fetch = FetchType.LAZY)
    private List<VictimRescueRecord> rescueRecords;
}