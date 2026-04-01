package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.DonationType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Donation extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DonationType type;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Donor donor;
}