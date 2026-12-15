package lk.ijse.drras.repository.victim;

import lk.ijse.drras.entity.victim.VictimRequestEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VictimRequestEventRepository extends JpaRepository<VictimRequestEvent, UUID> {

    List<VictimRequestEvent> findByVictimRequest_IdOrderByCreatedAtAscIdAsc(UUID victimRequestId);

    boolean existsByVictimRequest_Id(UUID victimRequestId);
}
