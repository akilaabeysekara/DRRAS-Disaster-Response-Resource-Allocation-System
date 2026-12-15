package lk.ijse.drras.entity.rescue;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.distribution.AidPackage;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lk.ijse.drras.enums.rescue.TeamPackageStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class TeamPackageAssignment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer packageCount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TeamPackageStatus status;

    @Size(max = 1000)
    @Column(length = 1000)
    private String notes;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private AidPackage aidPackage;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private RescueTeam rescueTeam;
}
