package lk.ijse.drras.entity.inventory;

import jakarta.persistence.*;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.resource.Resource;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter

@Table(
        uniqueConstraints = @UniqueConstraint(
                // composite unique constraint to
                // prevent duplicate inventory entries for same resource and relief center
                columnNames = {"reliefCenter_id","resource_id"}
        ),
        indexes = {
                @Index(name = "idx_inventory_resource", columnList = "resource_id"),
                @Index(name = "idx_inventory_center", columnList = "reliefCenter_id")
        }
)

public class Inventory extends BaseEntity {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private ReliefCenter reliefCenter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Resource resource;

    private Integer quantityAvailable;

    private Integer minimumThreshold;

    private Integer maximumCapacity;
}
