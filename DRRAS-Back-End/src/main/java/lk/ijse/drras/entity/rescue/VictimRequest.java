    package lk.ijse.drras.entity.rescue;

    import com.fasterxml.jackson.annotation.JsonBackReference;
    import jakarta.persistence.*;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.Pattern;
    import jakarta.validation.constraints.Size;
    import lk.ijse.drras.entity.base.BaseEntity;
    import lk.ijse.drras.entity.disaster.DisasterEvent;
    import lk.ijse.drras.entity.disaster.DisasterZone;
    import lk.ijse.drras.entity.location.GeoLocation;
    import lk.ijse.drras.entity.person.Recipient;
    import lk.ijse.drras.enums.disaster.EmergencyType;
    import lk.ijse.drras.enums.disaster.PriorityLevel;
    import lk.ijse.drras.enums.rescue.RequestStatus;
    import lk.ijse.drras.enums.rescue.VictimCondition;
    import lombok.Getter;
    import lombok.Setter;

    import java.util.List;

    @Entity
    @Getter
    @Setter
    @Table(indexes = {
            @Index(name="idx_request_status", columnList="status"),
            @Index(name="idx_request_disaster", columnList="disasterEvent_id")
    })
    public class VictimRequest extends BaseEntity {

        @Id
        private String id;

        @Enumerated(EnumType.STRING)
        private EmergencyType emergencyType;

        private String description;
        private Integer numberOfPeople;

        @Enumerated(EnumType.STRING)
        private VictimCondition victimCondition;


        private String contactName;
        private String contactNumber;


        @Enumerated(EnumType.STRING)
        private RequestStatus status;

        @Enumerated(EnumType.STRING)
        private PriorityLevel priorityLevel;

        private Double severityScore;


// relationships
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