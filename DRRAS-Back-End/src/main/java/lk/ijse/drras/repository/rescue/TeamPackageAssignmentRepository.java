package lk.ijse.drras.repository.rescue;

import jakarta.persistence.LockModeType;
import lk.ijse.drras.entity.rescue.TeamPackageAssignment;
import lk.ijse.drras.enums.rescue.TeamPackageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TeamPackageAssignmentRepository extends JpaRepository<TeamPackageAssignment, UUID> {

    boolean existsByRescueTeam_IdAndStatus(UUID rescueTeamId, TeamPackageStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from TeamPackageAssignment a where a.id = :id")
    Optional<TeamPackageAssignment> findByIdForUpdate(@Param("id") UUID id);
}
