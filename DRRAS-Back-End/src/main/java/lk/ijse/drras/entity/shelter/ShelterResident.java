package lk.ijse.drras.entity.shelter;

import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.victim.VictimRequest;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lk.ijse.drras.enums.shelter.ShelterResidentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class ShelterResident extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime checkInTime;

    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Integer peopleCount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShelterResidentStatus status;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Shelter shelter;

    @ManyToOne
    @JoinColumn(name = "victim_request_id")
    private VictimRequest victimRequest;
}