package lk.ijse.drras.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lk.ijse.drras.enums.ResponderType;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class RescueTeam extends BaseEntity {

    @Id
    private String id;

    private String teamName;

    private String organizationName;

    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    private ResponderType responderType;

    @OneToOne(fetch = FetchType.LAZY)
    private User user;

    @OneToMany(mappedBy = "rescueTeam", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<VictimRequest> assignedRequests;

    @OneToMany(mappedBy = "rescueTeam", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Volunteer> volunteers;

    @OneToMany(mappedBy = "rescueTeam", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<RescueTeamMember> teamMembers;
}