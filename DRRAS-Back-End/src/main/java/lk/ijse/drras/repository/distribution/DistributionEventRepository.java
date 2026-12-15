package lk.ijse.drras.repository.distribution;

import lk.ijse.drras.entity.distribution.DistributionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DistributionEventRepository extends JpaRepository<DistributionEvent, UUID> {

    List<DistributionEvent> findByDistribution_IdOrderByCreatedAtAscIdAsc(UUID distributionId);

    boolean existsByDistribution_Id(UUID distributionId);
}
