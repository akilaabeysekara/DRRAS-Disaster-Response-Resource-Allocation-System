package lk.ijse.drras.repository.person;

import lk.ijse.drras.entity.person.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PersonRepository extends JpaRepository<Person, UUID> {

    @Query(value = "select id from person where id = :id for update", nativeQuery = true)
    List<byte[]> lockById(@Param("id") UUID id);

    @Query("""
            select distinct p from Person p
            join RequestPerson link on link.person = p
            join link.victimRequest request
            where request.disasterEvent.id = :disasterId
              and (
                    (:phone is not null and p.phone = :phone)
                    or (:name is not null and lower(p.name) = lower(:name))
                  )
            """)
    List<Person> findPossibleMatches(
            @Param("disasterId") UUID disasterId,
            @Param("phone") String phone,
            @Param("name") String name
    );
}
