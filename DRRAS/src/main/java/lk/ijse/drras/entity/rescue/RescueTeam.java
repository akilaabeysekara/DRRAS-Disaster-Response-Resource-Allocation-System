package lk.ijse.drras.entity.rescue;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.EnumType;
//import jakarta.persistence.Enumerated;
//import jakarta.persistence.Id;
//import jakarta.persistence.OneToMany;
//import jakarta.persistence.OneToOne;
//import jakarta.persistence.FetchType;
import lk.ijse.drras.entity.operation.OperationTask;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.person.Volunteer;
import lk.ijse.drras.enums.rescue.TeamType;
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
    private TeamType teamType;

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

    @OneToMany(mappedBy = "assignedTeam", fetch = FetchType.LAZY)
    private List<OperationTask> tasks;
}