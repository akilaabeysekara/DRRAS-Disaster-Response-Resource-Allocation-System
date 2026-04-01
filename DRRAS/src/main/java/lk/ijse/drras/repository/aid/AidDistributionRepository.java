package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.AidDistribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AidDistributionRepository extends JpaRepository<AidDistribution, String> {

}