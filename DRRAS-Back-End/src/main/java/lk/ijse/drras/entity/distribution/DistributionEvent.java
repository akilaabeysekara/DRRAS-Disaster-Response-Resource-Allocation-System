package lk.ijse.drras.entity.distribution;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.user.User;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.distribution.AcknowledgementType;
import lk.ijse.drras.enums.distribution.DistributionEventType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class DistributionEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DistributionEventType eventType;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String message;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "distribution_id", nullable = false)
    private AidDistribution distribution;

    @ManyToOne
    @JoinColumn(name = "actor_id")
    private User actor;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AcknowledgementType acknowledgement;

    @Column(length = 255)
    private String acknowledgementReason;
}
