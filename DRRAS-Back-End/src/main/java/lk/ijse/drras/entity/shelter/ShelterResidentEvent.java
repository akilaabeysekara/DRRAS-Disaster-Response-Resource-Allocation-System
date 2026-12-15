package lk.ijse.drras.entity.shelter;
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
import lk.ijse.drras.enums.shelter.ShelterResidentEventType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class ShelterResidentEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShelterResidentEventType eventType;

    @NotBlank
    @Column(nullable = false, length = 500)
    private String message;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private ShelterResident shelterResident;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Shelter shelter;

    @ManyToOne
    @JoinColumn(name = "actor_id")
    private User actor;
}
