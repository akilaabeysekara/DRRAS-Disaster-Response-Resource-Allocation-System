package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.MissionVictim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionVictimRepository extends JpaRepository<MissionVictim, String> {

}