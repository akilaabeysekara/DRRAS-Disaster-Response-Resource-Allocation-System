package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.HouseholdMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, UUID> {

    List<HouseholdMember> findByPerson_IdAndLeftAtIsNull(UUID personId);

    List<HouseholdMember> findByHousehold_IdAndLeftAtIsNull(UUID householdId);

    List<HouseholdMember> findByHousehold_IdOrderByJoinedAtAscIdAsc(UUID householdId);
}
