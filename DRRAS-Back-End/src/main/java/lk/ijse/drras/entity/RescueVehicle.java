package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class RescueVehicle extends BaseEntity {

    @Id
    private String id; // VEH00001

    private String vehicleNumber;

    private String vehicleType;

    private Integer capacity;

    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation currentLocation;

    @OneToMany(mappedBy = "vehicle", fetch = FetchType.LAZY)
    private List<RescueMission> missions;

    @OneToMany(mappedBy = "vehicle", fetch = FetchType.LAZY)
    private List<VehicleAssignment> assignments;
}