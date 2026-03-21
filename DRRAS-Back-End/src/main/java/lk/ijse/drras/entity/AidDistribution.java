package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AidDistribution extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer quantityDistributed;
    private String distributionLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    private Recipient recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    private AidPackage aidPackage;

    @ManyToOne(fetch = FetchType.LAZY)
    private Responder responder;

    @ManyToOne(fetch = FetchType.LAZY)
    private ReliefCenter reliefCenter;
}