package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.ResidencyEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResidencyEventRepository extends JpaRepository<ResidencyEvent, UUID> {

    List<ResidencyEvent> findByPerson_IdOrderByCreatedAtAscIdAsc(UUID personId);
}
