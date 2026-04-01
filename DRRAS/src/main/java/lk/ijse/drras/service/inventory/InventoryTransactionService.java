package lk.ijse.drras.service.inventory;

import lk.ijse.drras.dto.inventory.inventorytransaction.*;

import java.util.List;

public interface InventoryTransactionService {

    //Create transaction
    InventoryTransactionResponseDTO createTransaction(InventoryTransactionCreateDTO dto);

    //Update transaction
    InventoryTransactionResponseDTO updateTransaction(String id, InventoryTransactionUpdateDTO dto);

    //Get one transaction
    InventoryTransactionResponseDTO getTransactionById(String id);

    //Get all transactions
    List<InventoryTransactionResponseDTO> getAllTransactions();

    //Delete transaction
    void deleteTransaction(String id);

}