package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DonationItem extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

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
}