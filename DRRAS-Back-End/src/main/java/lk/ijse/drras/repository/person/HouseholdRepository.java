package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.Household;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HouseholdRepository extends JpaRepository<Household, UUID> {

    @Query(value = "select id from household where id = :id for update", nativeQuery = true)
    List<byte[]> lockById(@Param("id") UUID id);
}
