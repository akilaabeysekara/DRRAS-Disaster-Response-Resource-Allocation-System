package lk.ijse.drras.entity.location;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.rescue.RescueVehicle;
import lk.ijse.drras.entity.resource.ResourceAllocation;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
public class SupplyRoute extends BaseEntity {

    @Id
    private String id;

    private String routeName;

    private Double distanceKm;

    private String transportType; // truck, boat, helicopter

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation origin;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation destination;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueVehicle vehicle;

    @OneToMany(mappedBy = "supplyRoute", fetch = FetchType.LAZY)
    private List<ResourceAllocation> allocations;
}