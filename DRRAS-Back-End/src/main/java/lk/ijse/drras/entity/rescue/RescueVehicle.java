package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.enums.rescue.VehicleType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class RescueVehicle extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    private String registrationNumber;

    private Integer capacity;

    private Boolean active;
    private Boolean available;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation currentLocation;

    @OneToMany(mappedBy = "vehicle", fetch = FetchType.LAZY)
    private List<RescueMission> missions;

    @OneToMany(mappedBy = "vehicle", fetch = FetchType.LAZY)
    private List<VehicleAssignment> assignments;
}