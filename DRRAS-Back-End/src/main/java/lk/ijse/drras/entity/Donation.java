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
    private String id;

    @Enumerated(EnumType.STRING)
    private DonationType donationType;

    private String description;

    @Column(nullable = true)
    private Integer quantity;

    @Column(nullable = true)
    private String unit;

    @ManyToOne(fetch = FetchType.LAZY)
    private Donor donor;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    private Resource resource;

    @OneToMany(mappedBy = "donation", fetch = FetchType.LAZY)
    private List<DonationPayment> payments;
}