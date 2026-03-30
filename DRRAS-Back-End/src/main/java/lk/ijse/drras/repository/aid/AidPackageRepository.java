package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.AidPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AidPackageRepository extends JpaRepository<AidPackage, String> {

}