package lk.ijse.drras.repository;

import lk.ijse.drras.entity.AidPackageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AidPackageItemRepository extends JpaRepository<AidPackageItem, String> {
}