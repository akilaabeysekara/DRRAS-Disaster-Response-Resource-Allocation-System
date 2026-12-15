package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.DisasterResidency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DisasterResidencyRepository extends JpaRepository<DisasterResidency, UUID> {

    Optional<DisasterResidency> findByPerson_IdAndDisasterEvent_Id(UUID personId, UUID disasterEventId);

    List<DisasterResidency> findByPerson_IdOrderByCreatedAtAscIdAsc(UUID personId);

    List<DisasterResidency> findByDisasterEvent_Id(UUID disasterEventId);
}
