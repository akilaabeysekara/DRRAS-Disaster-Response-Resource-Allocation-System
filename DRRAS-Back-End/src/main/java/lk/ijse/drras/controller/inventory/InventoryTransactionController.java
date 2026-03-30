package lk.ijse.drras.controller.inventory;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.inventory.inventorytransaction.*;
import lk.ijse.drras.service.inventory.InventoryTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory-transactions")
@RequiredArgsConstructor
public class InventoryTransactionController {

    private final InventoryTransactionService service;

    //Create transaction
    @PostMapping
    public InventoryTransactionResponseDTO create(
            @Valid @RequestBody InventoryTransactionCreateDTO dto
    ) {
        return service.createTransaction(dto);
    }

    //Update transaction
    @PutMapping("/{id}")
    public InventoryTransactionResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody InventoryTransactionUpdateDTO dto
    ) {
        return service.updateTransaction(id, dto);
    }

    //Get transaction by id
    @GetMapping("/{id}")
    public InventoryTransactionResponseDTO getById(
            @PathVariable String id
    ) {
        return service.getTransactionById(id);
    }

    //Get all transactions
    @GetMapping
    public List<InventoryTransactionResponseDTO> getAll() {
        return service.getAllTransactions();
    }

    //Delete transaction
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ) {
        service.deleteTransaction(id);
    }
}