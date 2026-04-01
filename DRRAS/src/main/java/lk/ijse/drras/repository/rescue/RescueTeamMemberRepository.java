package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueTeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RescueTeamMemberRepository extends JpaRepository<RescueTeamMember, String> {

    //Find members by rescue team
    List<RescueTeamMember> findByRescueTeam_Id(String rescueTeamId);

}