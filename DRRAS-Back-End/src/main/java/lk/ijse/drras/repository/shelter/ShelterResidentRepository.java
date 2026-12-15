package lk.ijse.drras.repository.shelter;

import lk.ijse.drras.entity.shelter.ShelterResident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public interface ShelterResidentRepository extends JpaRepository<ShelterResident, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from ShelterResident r where r.id = :id")
    Optional<ShelterResident> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select new lk.ijse.drras.repository.shelter.StayLocation(r.shelter.id, request.id)
            from ShelterResident r
            left join r.victimRequest request
            where r.id = :id
            """)
    Optional<StayLocation> findStayLocationById(@Param("id") UUID id);

    @Query(value = """
            select id from shelter_resident
            where victim_request_id = :requestId
              and status = 'CHECKED_IN'
            for update
            """, nativeQuery = true)
    List<byte[]> lockCheckedInIds(@Param("requestId") UUID requestId);

    @Query("""
            select r from ShelterResident r
            where (:shelterId is null or r.shelter.id = :shelterId)
              and (:requestId is null or r.victimRequest.id = :requestId)
              and (:activeOnly = false or r.status = lk.ijse.drras.enums.shelter.ShelterResidentStatus.CHECKED_IN)
            order by r.checkInTime asc, r.id asc
            """)
    List<ShelterResident> search(
            @Param("shelterId") UUID shelterId,
            @Param("requestId") UUID requestId,
            @Param("activeOnly") boolean activeOnly
    );

    @Query("""
            select r from ShelterResident r
            where (:shelterId is null or r.shelter.id = :shelterId)
              and (:requestId is null or r.victimRequest.id = :requestId)
              and (:activeOnly = false or r.status = lk.ijse.drras.enums.shelter.ShelterResidentStatus.CHECKED_IN)
            """)
    Page<ShelterResident> search(
            @Param("shelterId") UUID shelterId,
            @Param("requestId") UUID requestId,
            @Param("activeOnly") boolean activeOnly,
            Pageable pageable
    );
}
