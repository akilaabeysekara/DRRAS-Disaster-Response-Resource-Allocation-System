package lk.ijse.drras.entity.donation;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.entity.inventory.Inventory;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class DonationItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Positive(message = "Quantity must be greater than zero")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Donation donation;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Resource resource;

    @ManyToOne
    @JoinColumn
    private Inventory inventory;
}