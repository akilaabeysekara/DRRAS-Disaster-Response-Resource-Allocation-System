package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class DisasterZone extends BaseEntity {

    @Id
    private String id; // DZN00001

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