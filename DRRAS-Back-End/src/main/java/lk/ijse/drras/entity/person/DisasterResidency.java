package lk.ijse.drras.entity.person;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.disaster.DisasterEvent;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lk.ijse.drras.enums.person.ResidencyClass;
import lk.ijse.drras.enums.person.ResidencyContext;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "UKdisaster_residency", columnNames = {"person_id", "disaster_event_id"}))
public class DisasterResidency extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResidencyClass residency;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResidencyContext context;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Person person;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;
}
