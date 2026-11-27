package lk.ijse.drras.repository;

import lk.ijse.drras.entity.DistributionLine;
import lk.ijse.drras.enums.DistributionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DistributionLineRepository extends JpaRepository<DistributionLine, UUID> {

    List<DistributionLine> findByDistribution_IdOrderByResource_IdAsc(UUID distributionId);

    @Query("""
            select line from DistributionLine line
            where line.distribution.status = :status
              and line.distribution.victimRequest.disasterEvent.id = :disasterId
            """)
    List<DistributionLine> findByDisasterAndStatus(
            @Param("disasterId") UUID disasterId,
            @Param("status") DistributionStatus status
    );
}
