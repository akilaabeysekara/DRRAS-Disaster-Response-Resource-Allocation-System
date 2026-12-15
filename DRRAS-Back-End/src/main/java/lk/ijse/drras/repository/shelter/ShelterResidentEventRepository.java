package lk.ijse.drras.repository.shelter;

import lk.ijse.drras.entity.shelter.ShelterResidentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShelterResidentEventRepository extends JpaRepository<ShelterResidentEvent, UUID> {

    List<ShelterResidentEvent> findByShelterResident_IdOrderByCreatedAtAscIdAsc(UUID shelterResidentId);

    boolean existsByShelterResident_Id(UUID shelterResidentId);
}
