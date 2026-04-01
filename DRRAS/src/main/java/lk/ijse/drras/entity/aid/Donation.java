package lk.ijse.drras.entity.aid;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.person.Donor;
import lk.ijse.drras.enums.aid.DonationType;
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

    @ManyToOne(fetch = FetchType.LAZY)
    private Donor donor;

    @OneToMany(mappedBy = "donation", fetch = FetchType.LAZY)
    private List<DonationItem> items;

    @OneToMany(mappedBy = "donation", fetch = FetchType.LAZY)
    private List<DonationPayment> payments;
}