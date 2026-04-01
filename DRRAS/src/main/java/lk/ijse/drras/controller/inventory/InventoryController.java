package lk.ijse.drras.controller.inventory;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.inventory.inventory.*;
import lk.ijse.drras.service.inventory.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService service;

    //Create inventory
    @PostMapping
    public InventoryResponseDTO create(
            @Valid @RequestBody InventoryCreateDTO dto
    ) {
        return service.createInventory(dto);
    }

    //Update inventory
    @PutMapping
    public InventoryResponseDTO update(
            @Valid @RequestBody InventoryUpdateDTO dto
    ) {
        return service.updateInventory(dto);
    }

    //Get low stock alerts
    @GetMapping("/low-stock")
    public List<InventoryResponseDTO> checkLowStockAlert() {
        return service.checkLowStockAlert();
    }

    //Get inventory by id
    @GetMapping("/{id}")
    public InventoryResponseDTO getById(
            @PathVariable String id
    ) {
        return service.getInventoryById(id);
    }

    //Get all inventory
    @GetMapping
    public List<InventoryResponseDTO> getAll() {
        return service.getAllInventory();
    }

    //Delete inventory
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteInventory(id);
    }

}