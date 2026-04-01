package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.VictimRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VictimRequestRepository extends JpaRepository<VictimRequest, String> {

    //Find all requests of a disaster
    List<VictimRequest> findByDisasterEvent_Id(String disasterEventId);

    //Find all requests of a recipient
    List<VictimRequest> findByRecipient_Id(String recipientId);

}