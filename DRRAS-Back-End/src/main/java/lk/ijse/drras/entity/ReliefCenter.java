package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class ReliefCenter extends BaseEntity {

    @Id
    private String id;

    private String centerName;

    private Integer capacity;

    private String contactNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;


    @OneToMany(mappedBy = "reliefCenter", fetch = FetchType.LAZY)
    private List<Resource> resources;

    @OneToMany(mappedBy = "reliefCenter", fetch = FetchType.LAZY)
    private List<Inventory> inventories;
}