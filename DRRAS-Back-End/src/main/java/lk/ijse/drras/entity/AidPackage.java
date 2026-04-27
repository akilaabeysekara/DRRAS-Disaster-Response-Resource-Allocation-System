package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lk.ijse.drras.enums.AidPackageType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AidPackage extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "aid_package_type", nullable = false, length = 50)
    private AidPackageType type;

    @Column(columnDefinition = "TEXT")
    private String description;
}