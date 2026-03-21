package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.DonationType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Donation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DonationType donationType;

    private String description;
    private Integer quantity;
    private String unit;

    @ManyToOne(fetch = FetchType.LAZY)
    private Donor donor;

    @ManyToOne(fetch = FetchType.LAZY)
    private Resource resource;

    @OneToMany(mappedBy = "donation", fetch = FetchType.LAZY)
    private List<DonationPayment> payments;
}
