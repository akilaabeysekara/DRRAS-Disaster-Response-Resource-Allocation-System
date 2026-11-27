package lk.ijse.drras.repository;

import lk.ijse.drras.entity.Shelter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShelterRepository extends JpaRepository<Shelter, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shelter s where s.id = :id")
    Optional<Shelter> findByIdForUpdate(@Param("id") UUID id);

    long countByLocation_Id(UUID locationId);

    @Query("""
            select s from Shelter s
            join s.location location
            where s.status = lk.ijse.drras.enums.ShelterStatus.OPEN
              and (s.capacity - s.currentOccupancy) >= :people
              and (:district is null or location.district = :district)
              and (:province is null or location.province = :province)
            order by (s.capacity - s.currentOccupancy) desc, s.name asc, s.id asc
            """)
    List<Shelter> findAvailable(
            @Param("district") String district,
            @Param("province") String province,
            @Param("people") int people
    );
}
