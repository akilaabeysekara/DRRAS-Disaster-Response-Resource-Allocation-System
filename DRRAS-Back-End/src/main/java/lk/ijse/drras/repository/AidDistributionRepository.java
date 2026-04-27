package lk.ijse.drras.repository;

import lk.ijse.drras.entity.AidDistribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AidDistributionRepository extends JpaRepository<AidDistribution, String> {
}