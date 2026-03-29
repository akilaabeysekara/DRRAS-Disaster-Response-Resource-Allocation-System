package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueTeam;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RescueTeamRepository extends JpaRepository<RescueTeam, String> {

    //Find team by user id
    RescueTeam findByUser_Id(String userId);

}