package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueMission;
import lk.ijse.drras.enums.rescue.RescueStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RescueMissionRepository extends JpaRepository<RescueMission, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from RescueMission m where m.id = :id")
    Optional<RescueMission> findByIdForUpdate(@Param("id") UUID id);

    @Query("select m.rescueTeam.id from RescueMission m where m.id = :id")
    Optional<UUID> findTeamIdById(@Param("id") UUID id);

    @Query("select m.victimRequest.id from RescueMission m where m.id = :id")
    Optional<UUID> findRequestIdById(@Param("id") UUID id);

    boolean existsByRescueTeam_IdAndStatusIn(UUID teamId, Collection<RescueStatus> statuses);

    @Query(value = """
            select id from rescue_mission
            where victim_request_id = :requestId
              and status in ('PENDING', 'IN_PROGRESS')
            for update
            """, nativeQuery = true)
    List<byte[]> lockActiveIds(@Param("requestId") UUID requestId);

    boolean existsByVictimRequest_IdAndStatusIn(UUID requestId, Collection<RescueStatus> statuses);

    List<RescueMission> findByVictimRequest_IdAndStatusIn(UUID requestId, Collection<RescueStatus> statuses);

    boolean existsByRescueTeam_Id(UUID teamId);

    List<RescueMission> findByRescueTeam_IdAndStatusIn(UUID teamId, Collection<RescueStatus> statuses);
}
