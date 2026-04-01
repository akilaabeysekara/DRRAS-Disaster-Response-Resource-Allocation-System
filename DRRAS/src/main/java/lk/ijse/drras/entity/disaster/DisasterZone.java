package lk.ijse.drras.entity.disaster;

import jakarta.persistence.*;
import lk.ijse.drras.entity.resource.ResourceRequest;
import lk.ijse.drras.entity.rescue.VictimRequest;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class DisasterZone extends BaseEntity {

    @Id
    private String id;

    private String zoneName;

    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    @OneToMany(mappedBy = "disasterZone", fetch = FetchType.LAZY)
    private List<VictimRequest> victimRequests;

    @OneToMany(mappedBy = "disasterZone", fetch = FetchType.LAZY)
    private List<ResourceRequest> resourceRequests;
}