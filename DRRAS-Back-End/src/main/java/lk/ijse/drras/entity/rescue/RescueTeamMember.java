package lk.ijse.drras.entity.rescue;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.enums.person.MemberRole;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class RescueTeamMember extends BaseEntity {

    @Id
    private String id;

    private String name;

    private String phone;

    @Enumerated(EnumType.STRING)
    private MemberRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    private RescueTeam rescueTeam;
}