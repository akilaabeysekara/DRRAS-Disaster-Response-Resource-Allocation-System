package lk.ijse.drras.mapper.inventory;

import lk.ijse.drras.dto.inventory.inventory.InventoryInternalDTO;
import lk.ijse.drras.dto.inventory.inventory.InventoryCreateDTO;
import lk.ijse.drras.dto.inventory.inventory.InventoryUpdateDTO;
import lk.ijse.drras.dto.inventory.inventory.InventoryResponseDTO;
import lk.ijse.drras.entity.aid.ReliefCenter;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.resource.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class InventoryMapper {

    // RequestDTO >>>> Entity

    public Inventory toEntity(InventoryCreateDTO dto) {

        Inventory inventory = new Inventory();

        ReliefCenter reliefCenter = new ReliefCenter();
        reliefCenter.setId(dto.getReliefCenterId());

        Resource resource = new Resource();
        resource.setId(dto.getResourceId());

        inventory.setReliefCenter(reliefCenter);
        inventory.setResource(resource);

        inventory.setQuantityAvailable(dto.getQuantityAvailable());
        inventory.setMinimumThreshold(dto.getMinimumThreshold());
        inventory.setMaximumCapacity(dto.getMaximumCapacity());

        return inventory;
    }


    // Entity >>>> ResponseDTO

    public InventoryResponseDTO toResponseDTO(Inventory entity) {

        InventoryResponseDTO dto = new InventoryResponseDTO();

        dto.setId(entity.getId());

        dto.setReliefCenterId(entity.getReliefCenter().getId());
        dto.setResourceId(entity.getResource().getId());

        dto.setQuantityAvailable(entity.getQuantityAvailable());
        dto.setMinimumThreshold(entity.getMinimumThreshold());
        dto.setMaximumCapacity(entity.getMaximumCapacity());

        return dto;
    }


    // Entity >>>> Internal DTO

    public InventoryInternalDTO toDTO(Inventory entity) {

        InventoryInternalDTO dto = new InventoryInternalDTO();

        dto.setId(entity.getId());

        dto.setReliefCenterId(entity.getReliefCenter().getId());
        dto.setResourceId(entity.getResource().getId());

        dto.setQuantityAvailable(entity.getQuantityAvailable());
        dto.setMinimumThreshold(entity.getMinimumThreshold());
        dto.setMaximumCapacity(entity.getMaximumCapacity());

        return dto;
    }


    // UpdateDTO >>>> Entity

    public void updateEntity(InventoryUpdateDTO dto, Inventory entity) {

        entity.setQuantityAvailable(dto.getQuantityAvailable());
        entity.setMinimumThreshold(dto.getMinimumThreshold());
        entity.setMaximumCapacity(dto.getMaximumCapacity());
    }


    public List<InventoryResponseDTO> toResponseDTOList(List<Inventory> entities) {

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}