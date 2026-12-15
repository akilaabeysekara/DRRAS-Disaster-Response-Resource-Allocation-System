package lk.ijse.drras.repository.shelter;

import lk.ijse.drras.entity.shelter.ShelterEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShelterEventRepository extends JpaRepository<ShelterEvent, UUID> {

    List<ShelterEvent> findByShelter_IdOrderByCreatedAtAscIdAsc(UUID shelterId);

    boolean existsByShelter_Id(UUID shelterId);
}
