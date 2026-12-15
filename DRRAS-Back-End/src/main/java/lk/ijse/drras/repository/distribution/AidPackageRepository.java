package lk.ijse.drras.repository.distribution;

import lk.ijse.drras.entity.distribution.AidPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface AidPackageRepository extends JpaRepository<AidPackage, UUID> {
}