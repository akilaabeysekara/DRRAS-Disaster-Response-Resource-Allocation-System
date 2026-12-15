package lk.ijse.drras.entity.person;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.disaster.DisasterEvent;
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
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.person.ResidencyClass;
import lk.ijse.drras.enums.person.ResidencyContext;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class ResidencyEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResidencyClass previousResidency;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResidencyClass newResidency;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResidencyContext previousContext;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResidencyContext newContext;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Person person;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;
}
