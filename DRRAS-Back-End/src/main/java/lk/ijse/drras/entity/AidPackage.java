package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class AidPackage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String packageName;
    private String description;

    @OneToMany(mappedBy = "aidPackage", fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<AidPackageItem> items;
}
