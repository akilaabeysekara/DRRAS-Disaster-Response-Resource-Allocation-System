package lk.ijse.drras.entity.aid;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AidPackageItem extends BaseEntity {

    @Id
    private String id;

    private Integer quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    private AidPackage aidPackage;

    @ManyToOne(fetch = FetchType.LAZY)
    private Resource resource;
}