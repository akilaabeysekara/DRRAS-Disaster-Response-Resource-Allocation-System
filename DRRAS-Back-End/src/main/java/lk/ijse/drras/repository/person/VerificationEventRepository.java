package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.VerificationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VerificationEventRepository extends JpaRepository<VerificationEvent, UUID> {

    List<VerificationEvent> findByPerson_IdOrderByCreatedAtAscIdAsc(UUID personId);

    List<VerificationEvent> findByHousehold_IdOrderByCreatedAtAscIdAsc(UUID householdId);
}
