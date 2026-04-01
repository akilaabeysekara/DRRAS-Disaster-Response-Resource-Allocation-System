package lk.ijse.drras.service.inventory.impl;

import jakarta.transaction.Transactional;
import lk.ijse.drras.dto.inventory.inventorytransaction.*;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.inventory.InventoryTransaction;
import lk.ijse.drras.mapper.inventory.InventoryTransactionMapper;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.inventory.InventoryTransactionRepository;
import lk.ijse.drras.service.inventory.InventoryTransactionService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryTransactionServiceImpl implements InventoryTransactionService {

    private final InventoryTransactionRepository transactionRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionMapper mapper;
    private final IdGenerator idGenerator;

    //Create inventory transaction
    @Transactional
    @Override
    public InventoryTransactionResponseDTO createTransaction(InventoryTransactionCreateDTO dto) {

        //Find inventory
        Inventory inventory = inventoryRepository.findById(dto.getInventoryId())
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        //Convert dto >>> entity
        InventoryTransaction entity = mapper.toEntity(dto, inventory);

        //Generate transaction ID
        entity.setId(idGenerator.generate("inventory_transaction", "ITR"));

        //******** STOCK UPDATE LOGIC ********

        int currentStock = inventory.getQuantityAvailable();
        int amount = dto.getQuantity();

        switch (dto.getType()) {

            case STOCK_IN:

                //Check max capacity
                if (inventory.getMaximumCapacity() != null &&
                        currentStock + amount > inventory.getMaximumCapacity()) {

                    throw new RuntimeException("Inventory capacity exceeded");
                }

                inventory.setQuantityAvailable(currentStock + amount);
                break;

            case STOCK_OUT:

                //Check if enough stock
                if (currentStock < amount) {
                    throw new RuntimeException("Not enough stock available");
                }

                inventory.setQuantityAvailable(currentStock - amount);
                break;

            case ADJUSTMENT:

                //Direct adjustment
                inventory.setQuantityAvailable(amount);
                break;

            default:
                throw new RuntimeException("Invalid transaction type");
        }

        //Save updated inventory
        inventoryRepository.save(inventory);

        //Check low stock alert
        checkLowStockAlert(inventory);

        //Save transaction history
        transactionRepository.save(entity);

        //Return response
        return mapper.toResponseDTO(entity);
    }

    //Update transaction
    @Override
    public InventoryTransactionResponseDTO updateTransaction(String id, InventoryTransactionUpdateDTO dto) {

        InventoryTransaction entity = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        mapper.updateEntity(dto, entity);

        transactionRepository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get transaction by ID
    @Override
    public InventoryTransactionResponseDTO getTransactionById(String id) {

        InventoryTransaction entity = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all transactions
    @Override
    public List<InventoryTransactionResponseDTO> getAllTransactions() {

        List<InventoryTransaction> list = transactionRepository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete transaction
    @Override
    public void deleteTransaction(String id) {

        InventoryTransaction entity = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));

        transactionRepository.delete(entity);
    }

    //Check if inventory below threshold
    private void checkLowStockAlert(Inventory inventory) {

        if (inventory.getMinimumThreshold() != null &&
                inventory.getQuantityAvailable() < inventory.getMinimumThreshold()) {

            //Later this will trigger Alert entity
            System.out.println("Low stock alert for inventory: " + inventory.getId());
        }
    }
}