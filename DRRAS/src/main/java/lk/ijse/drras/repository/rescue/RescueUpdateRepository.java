package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RescueUpdateRepository extends JpaRepository<RescueUpdate, String> {

    //Find updates by mission
    List<RescueUpdate> findByRescueMissionId(String missionId);

}