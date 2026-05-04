package lk.ijse.drras.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter; import lombok.Setter;
@Entity
@Getter
@Setter

public class Inventory extends BaseEntity {
    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotNull
    @PositiveOrZero
    @Column(nullable = false)
    private Integer quantityAvailable ;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Resource resource;

}
