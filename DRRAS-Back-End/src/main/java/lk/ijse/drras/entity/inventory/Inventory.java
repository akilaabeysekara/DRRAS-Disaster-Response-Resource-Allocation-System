package lk.ijse.drras.entity.inventory;

import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.geo.GeoLocation;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter; import lombok.Setter;
import java.util.UUID;
@Entity
@Getter
@Setter

public class Inventory extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer quantityAvailable;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer quantityReserved = 0;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Resource resource;

    @ManyToOne
    @JoinColumn(name = "location_id")
    private GeoLocation location;

}
