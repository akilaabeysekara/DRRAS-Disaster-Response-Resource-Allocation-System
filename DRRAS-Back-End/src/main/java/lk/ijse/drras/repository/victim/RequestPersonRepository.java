package lk.ijse.drras.repository.victim;

import lk.ijse.drras.entity.victim.RequestPerson;
import lk.ijse.drras.enums.victim.RequestPersonRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequestPersonRepository extends JpaRepository<RequestPerson, UUID> {

    boolean existsByVictimRequest_IdAndPerson_Id(UUID victimRequestId, UUID personId);

    boolean existsByVictimRequest_IdAndRole(UUID victimRequestId, RequestPersonRole role);

    Optional<RequestPerson> findByVictimRequest_IdAndPerson_Id(UUID victimRequestId, UUID personId);

    List<RequestPerson> findByPerson_Id(UUID personId);

    List<RequestPerson> findByVictimRequest_DisasterEvent_Id(UUID disasterEventId);

    List<RequestPerson> findByVictimRequest_Id(UUID victimRequestId);
}
