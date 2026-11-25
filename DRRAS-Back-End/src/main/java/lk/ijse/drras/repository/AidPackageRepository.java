package lk.ijse.drras.repository;

import lk.ijse.drras.entity.AidPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface AidPackageRepository extends JpaRepository<AidPackage, UUID> {
}