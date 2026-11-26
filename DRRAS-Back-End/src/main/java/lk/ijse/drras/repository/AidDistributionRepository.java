package lk.ijse.drras.repository;

import lk.ijse.drras.entity.AidDistribution;
import lk.ijse.drras.enums.DistributionStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AidDistributionRepository extends JpaRepository<AidDistribution, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from AidDistribution d where d.id = :id")
    Optional<AidDistribution> findByIdForUpdate(@Param("id") UUID id);

    boolean existsByAidPackage_IdAndVictimRequest_IdAndStatusIn(
            UUID aidPackageId,
            UUID victimRequestId,
            Collection<DistributionStatus> statuses);

    boolean existsByAidPackage_IdAndStatusIn(UUID aidPackageId, Collection<DistributionStatus> statuses);
}