package lk.ijse.drras.entity.person;
import lk.ijse.drras.entity.BaseEntity;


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
import lk.ijse.drras.enums.person.MembershipReason;
import lk.ijse.drras.enums.person.MembershipRole;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class HouseholdMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipRole role;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MembershipReason reason;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime joinedAt;

    private LocalDateTime leftAt;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Household household;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Person person;

    @ManyToOne
    @JoinColumn(name = "guardian_person_id")
    private Person guardian;
}
