package lk.ijse.drras.entity.distribution;
import lk.ijse.drras.entity.BaseEntity;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lk.ijse.drras.enums.distribution.AidPackageType;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class AidPackage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "aid_package_type", nullable = false, length = 50)
    private AidPackageType type;

    @Column(columnDefinition = "TEXT")
    private String description;
}