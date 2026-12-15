package lk.ijse.drras.service.inventory;

import lk.ijse.drras.dto.inventory.InventoryDTO;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface InventoryService {

    InventoryDTO createInventory(InventoryDTO dto);

    InventoryDTO updateInventory(UUID id, InventoryDTO dto);

    InventoryDTO getInventoryById(UUID id);

    List<InventoryDTO> getAllInventory(UUID resourceId);

    PageResponse<InventoryDTO> pageInventory(UUID resourceId, Pageable pageable);

    List<InventoryDTO> getLowStock(Integer threshold);

    PageResponse<InventoryDTO> pageLowStock(Integer threshold, Pageable pageable);

    InventoryDTO adjust(UUID id, int quantityOnHand, String reason);

    void deleteInventory(UUID id);
}