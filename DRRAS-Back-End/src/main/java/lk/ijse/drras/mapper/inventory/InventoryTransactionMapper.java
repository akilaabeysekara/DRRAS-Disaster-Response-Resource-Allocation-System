package lk.ijse.drras.mapper.inventory;

import lk.ijse.drras.dto.inventory.inventorytransaction.InventoryTransactionCreateDTO;
import lk.ijse.drras.dto.inventory.inventorytransaction.InventoryTransactionUpdateDTO;
import lk.ijse.drras.dto.inventory.inventorytransaction.InventoryTransactionResponseDTO;
import lk.ijse.drras.dto.inventory.inventorytransaction.InventoryTransactionInternalDTO;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.inventory.InventoryTransaction;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InventoryTransactionMapper {

    // CreateDTO >>>> Entity
    public InventoryTransaction toEntity(InventoryTransactionCreateDTO dto, Inventory inventory) {

        InventoryTransaction entity = new InventoryTransaction();

        entity.setInventory(inventory);
        entity.setQuantity(dto.getQuantity());
        entity.setType(dto.getType());
        entity.setReferenceId(dto.getReferenceId());
        entity.setNotes(dto.getNotes());
        entity.setTransactionTime(dto.getTransactionTime());

        return entity;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(InventoryTransactionUpdateDTO dto, InventoryTransaction entity) {

        entity.setQuantity(dto.getQuantity());
        entity.setType(dto.getType());
        entity.setReferenceId(dto.getReferenceId());
        entity.setNotes(dto.getNotes());
        entity.setTransactionTime(dto.getTransactionTime());
    }

    // Entity >>>> ResponseDTO
    public InventoryTransactionResponseDTO toResponseDTO(InventoryTransaction entity) {

        InventoryTransactionResponseDTO dto = new InventoryTransactionResponseDTO();

        dto.setId(entity.getId());
        dto.setInventoryId(entity.getInventory().getId());
        dto.setQuantity(entity.getQuantity());
        dto.setType(entity.getType());
        dto.setReferenceId(entity.getReferenceId());
        dto.setNotes(entity.getNotes());
        dto.setTransactionTime(entity.getTransactionTime());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Entity >>>> InternalDTO
    public InventoryTransactionInternalDTO toInternalDTO(InventoryTransaction entity) {

        InventoryTransactionInternalDTO dto = new InventoryTransactionInternalDTO();

        dto.setId(entity.getId());
        dto.setInventoryId(entity.getInventory().getId());
        dto.setQuantity(entity.getQuantity());
        dto.setType(entity.getType());
        dto.setReferenceId(entity.getReferenceId());
        dto.setNotes(entity.getNotes());
        dto.setTransactionTime(entity.getTransactionTime());

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<InventoryTransactionResponseDTO> toResponseDTOList(List<InventoryTransaction> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> InternalDTO List
    public List<InventoryTransactionInternalDTO> toInternalDTOList(List<InventoryTransaction> entities) {
        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }
}