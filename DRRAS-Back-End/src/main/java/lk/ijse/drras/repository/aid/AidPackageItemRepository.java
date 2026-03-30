package lk.ijse.drras.repository.aid;

import lk.ijse.drras.entity.aid.AidPackageItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AidPackageItemRepository extends JpaRepository<AidPackageItem, String> {

    //Find items by aid package
    List<AidPackageItem> findByAidPackage_Id(String aidPackageId);

}