package lk.ijse.drras.entity.victim;
import lk.ijse.drras.entity.BaseEntity;
import lk.ijse.drras.entity.person.Person;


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
import lk.ijse.drras.enums.victim.RequestPersonRole;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@Table(uniqueConstraints = @UniqueConstraint(name = "UKrequest_person", columnNames = {"victim_request_id", "person_id"}))
public class RequestPerson extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RequestPersonRole role;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private VictimRequest victimRequest;

    @NotNull
    @ManyToOne
    @JoinColumn(nullable = false)
    private Person person;
}
