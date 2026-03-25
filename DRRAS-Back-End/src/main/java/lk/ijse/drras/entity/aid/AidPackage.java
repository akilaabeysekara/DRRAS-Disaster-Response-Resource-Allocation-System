package lk.ijse.drras.entity.aid;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class AidPackage extends BaseEntity {

    @Id
    private String id;

    private String packageName;
    private String description;

    @OneToMany(mappedBy = "aidPackage", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<AidPackageItem> items;
}