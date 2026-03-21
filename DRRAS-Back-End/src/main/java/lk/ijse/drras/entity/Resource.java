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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String resourceName;

    @Enumerated(EnumType.STRING)
    private ResourceType resourceType;

    private Integer availableQuantity;
    private String unit;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;
}
