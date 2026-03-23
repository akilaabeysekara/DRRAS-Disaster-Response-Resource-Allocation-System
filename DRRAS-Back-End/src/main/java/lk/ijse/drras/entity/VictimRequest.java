    package lk.ijse.drras.entity;

    import com.fasterxml.jackson.annotation.JsonBackReference;
    import jakarta.persistence.*;
    import lk.ijse.drras.enums.*;
    import lombok.Getter;
    import lombok.Setter;

    import java.util.List;

    @Entity
    @Getter
    @Setter
    @Table(
            indexes = {
                    @Index(name = "idx_request_status", columnList = "status")
            }
    )
    public class VictimRequest extends BaseEntity {

        @Id
        private String id;

        @Enumerated(EnumType.STRING)
        private EmergencyType emergencyType;

        private String description;
        private Integer numberOfPeople;

        @Enumerated(EnumType.STRING)
        private VictimCondition victimCondition;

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
        private RescueTeam rescueTeam;

        @ManyToOne(fetch = FetchType.LAZY)
        private DisasterEvent disasterEvent;

        @ManyToOne(fetch = FetchType.LAZY)
        private GeoLocation location;

        @ManyToOne(fetch = FetchType.LAZY)
        private DisasterZone disasterZone;

        @OneToMany(mappedBy = "victimRequest", fetch = FetchType.LAZY)
        private List<MissionVictim> missions;

    }