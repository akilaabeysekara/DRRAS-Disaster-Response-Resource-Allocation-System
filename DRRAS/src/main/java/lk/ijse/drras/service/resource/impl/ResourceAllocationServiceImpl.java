package lk.ijse.drras.service.resource.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationCreateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationUpdateDTO;
import lk.ijse.drras.dto.resource.resourceallocation.ResourceAllocationResponseDTO;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.resource.ResourceAllocation;
import lk.ijse.drras.mapper.resource.ResourceAllocationMapper;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.resource.ResourceAllocationRepository;
import lk.ijse.drras.service.resource.ResourceAllocationService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ResourceAllocationServiceImpl implements ResourceAllocationService {

    private final ResourceAllocationRepository repository;
    private final InventoryRepository inventoryRepository;
    private final ResourceAllocationMapper mapper;
    private final IdGenerator idGenerator;

    //Create allocation
    @Override
    public ResourceAllocationResponseDTO create(ResourceAllocationCreateDTO dto) {

        //Convert DTO >>> Entity
        ResourceAllocation entity = mapper.toEntity(dto);

        //Generate ID
        entity.setId(idGenerator.generate("resource_allocation", "RAL"));

        //Find inventory by resource
        Inventory inventory = inventoryRepository.findByResourceId(dto.getResourceId())
                .orElseThrow(() -> new RuntimeException("Inventory not found for resource"));

        //Check stock availability
        if (inventory.getQuantityAvailable() < dto.getAllocatedQuantity()) {
            throw new RuntimeException("Not enough resource quantity available");
        }

        //Deduct quantity
        inventory.setQuantityAvailable(
                inventory.getQuantityAvailable() - dto.getAllocatedQuantity()
        );

        //Save updated inventory
        inventoryRepository.save(inventory);

        //Set allocation time if null
        if (entity.getAllocatedAt() == null) {
            entity.setAllocatedAt(LocalDateTime.now());
        }

        //Save allocation
        repository.save(entity);

        //Return response
        return mapper.toResponseDTO(entity);
    }

    //Update allocation
    @Override
    public ResourceAllocationResponseDTO update(String id, ResourceAllocationUpdateDTO dto) {

        //Find allocation
        ResourceAllocation entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource allocation not found"));

        //Update fields
        mapper.updateEntity(entity, dto);

        repository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Get allocation by id
    @Override
    public ResourceAllocationResponseDTO getById(String id) {

        ResourceAllocation entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource allocation not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all allocations
    @Override
    public List<ResourceAllocationResponseDTO> getAll() {

        List<ResourceAllocation> list = repository.findAll();

        return mapper.toResponseDTOList(list);
    }

    //Delete allocation
    @Override
    public void delete(String id) {

        ResourceAllocation entity = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resource allocation not found"));

        repository.delete(entity);
    }
}