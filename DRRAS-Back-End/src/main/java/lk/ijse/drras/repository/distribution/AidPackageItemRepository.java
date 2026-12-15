package lk.ijse.drras.repository.distribution;

import lk.ijse.drras.entity.distribution.AidPackageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AidPackageItemRepository extends JpaRepository<AidPackageItem, UUID> {

    List<AidPackageItem> findByAidPackage_Id(UUID aidPackageId);

    Optional<AidPackageItem> findByAidPackage_IdAndResource_Id(UUID aidPackageId, UUID resourceId);
}