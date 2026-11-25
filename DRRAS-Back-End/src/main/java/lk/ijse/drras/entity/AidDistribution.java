package lk.ijse.drras.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Entity
@Getter
@Setter
public class AidDistribution extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer packageCount;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private AidPackage aidPackage;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private VictimRequest victimRequest;
}