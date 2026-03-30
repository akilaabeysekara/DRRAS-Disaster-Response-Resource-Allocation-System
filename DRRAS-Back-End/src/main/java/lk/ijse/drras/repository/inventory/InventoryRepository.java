package lk.ijse.drras.repository.inventory;

import lk.ijse.drras.entity.inventory.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, String> {

    //Find inventory by relief center and resource
    Optional<Inventory> findByReliefCenter_IdAndResource_Id(String reliefCenterId, String resourceId);


    //Find inventories where stock is below minimum threshold
    @Query("""
    SELECT i FROM Inventory i
    WHERE i.quantityAvailable < i.minimumThreshold
    """)
    List<Inventory> findLowStockItems();


    //Find inventory by resource
    Optional<Inventory> findByResourceId(String resourceId);

}