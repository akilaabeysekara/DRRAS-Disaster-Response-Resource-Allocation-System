package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Resource extends BaseEntity {

    @Id
    private String id;

    private String resourceName;

    @Enumerated(EnumType.STRING)
    private ResourceType resourceType;

    private String unit;

    @Version
    private Long version;   // optimistic locking column

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;

    @OneToMany(mappedBy = "resource", fetch = FetchType.LAZY)
    private List<ResourceAllocation> allocations;

    @OneToMany(mappedBy = "resource", fetch = FetchType.LAZY)
    private List<Inventory> inventories;
}