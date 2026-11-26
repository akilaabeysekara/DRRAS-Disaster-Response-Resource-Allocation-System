package lk.ijse.drras.repository;

import lk.ijse.drras.entity.VictimRequest;
import lk.ijse.drras.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface VictimRequestRepository extends JpaRepository<VictimRequest, UUID> {

    List<VictimRequest> findByStatusIn(Collection<RequestStatus> statuses);
}