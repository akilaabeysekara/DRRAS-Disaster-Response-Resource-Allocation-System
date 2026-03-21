package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lk.ijse.drras.enums.EmergencyType;
import lk.ijse.drras.enums.PriorityLevel;
import lk.ijse.drras.enums.RequestStatus;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class VictimRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private EmergencyType emergencyType;

    private String description;
    private Integer numberOfPeople;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;

    @Enumerated(EnumType.STRING)
    private PriorityLevel priorityLevel;

    private Double severityScore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    private Recipient recipient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    private Responder responder;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;
}