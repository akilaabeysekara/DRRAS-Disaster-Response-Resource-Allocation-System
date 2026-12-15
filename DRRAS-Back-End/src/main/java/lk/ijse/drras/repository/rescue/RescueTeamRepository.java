package lk.ijse.drras.repository.rescue;

import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.enums.rescue.RescueStatus;
import lk.ijse.drras.enums.rescue.TeamType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RescueTeamRepository extends JpaRepository<RescueTeam, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from RescueTeam t where t.id = :id")
    Optional<RescueTeam> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select t from RescueTeam t
            where t.available = true
              and t.capacity >= :people
              and t.teamType in :types
              and not exists (
                select m.id from RescueMission m
                where m.rescueTeam = t
                  and m.status in :activeStatuses
              )
            order by t.capacity asc, t.teamName asc, t.id asc
            """)
    List<RescueTeam> findAvailableForAssignment(
            @Param("people") int people,
            @Param("types") Collection<TeamType> types,
            @Param("activeStatuses") Collection<RescueStatus> activeStatuses);
}
