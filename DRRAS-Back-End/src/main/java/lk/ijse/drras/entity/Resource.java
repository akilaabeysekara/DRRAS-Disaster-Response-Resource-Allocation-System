package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.ResourceType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Resource extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResourceType type;
}