package lk.ijse.drras.entity.aid;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.resource.Resource;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DonationItem extends BaseEntity {

    @Id
    private String id;

    private Integer quantity;

    private String unit;

    @ManyToOne(fetch = FetchType.LAZY)
    private Donation donation;

    @ManyToOne(fetch = FetchType.LAZY)
    private Resource resource;
}
