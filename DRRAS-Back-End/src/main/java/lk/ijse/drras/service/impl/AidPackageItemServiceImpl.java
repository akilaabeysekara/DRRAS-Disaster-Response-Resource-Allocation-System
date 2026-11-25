package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.AidPackageItemDTO;
import lk.ijse.drras.entity.AidPackage;
import lk.ijse.drras.entity.AidPackageItem;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.AidPackageItemRepository;
import lk.ijse.drras.repository.AidPackageRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.AidPackageItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AidPackageItemServiceImpl implements AidPackageItemService {

    private final AidPackageItemRepository aidPackageItemRepository;
    private final AidPackageRepository aidPackageRepository;
    private final ResourceRepository resourceRepository;

    //Create
    @Override
    public AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto) {

        AidPackage aidPackage = aidPackageRepository.findById(UUID.fromString(dto.getAidPackageId()))
                .orElseThrow(() -> new CustomException("Aid package not found"));

        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new CustomException("Resource not found"));

        AidPackageItem item = new AidPackageItem();

//        System.out.println("Generated ID: " + item.getId());
        item.setQuantity(dto.getQuantity());
        item.setAidPackage(aidPackage);
        item.setResource(resource);

        AidPackageItem saved = aidPackageItemRepository.save(item);

        return convertToDTO(saved);
    }

    //Update
    @Override
    public AidPackageItemDTO updateAidPackageItem(UUID id, AidPackageItemDTO dto) {

        AidPackageItem item = aidPackageItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package item not found"));

        if (dto.getQuantity() != null) {
            item.setQuantity(dto.getQuantity());
        }

        if (dto.getAidPackageId() != null &&
                !dto.getAidPackageId().equals(item.getAidPackage().getId().toString())) {

            AidPackage aidPackage = aidPackageRepository.findById(UUID.fromString(dto.getAidPackageId()))
                    .orElseThrow(() -> new CustomException("Aid package not found"));

            item.setAidPackage(aidPackage);
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(item.getResource().getId().toString())) {

            Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                    .orElseThrow(() -> new CustomException("Resource not found"));

            item.setResource(resource);
        }

        AidPackageItem updated = aidPackageItemRepository.save(item);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public AidPackageItemDTO getAidPackageItemById(UUID id) {

        AidPackageItem item = aidPackageItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package item not found"));

        return convertToDTO(item);
    }

    //Get all
    @Override
    public List<AidPackageItemDTO> getAllAidPackageItems() {

        return aidPackageItemRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete
    @Override
    public void deleteAidPackageItem(UUID id) {

        AidPackageItem item = aidPackageItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package item not found"));

        aidPackageItemRepository.delete(item);
    }

    //Convert Entity → DTO
    private AidPackageItemDTO convertToDTO(AidPackageItem item) {

        AidPackageItemDTO dto = new AidPackageItemDTO();

        dto.setId(item.getId().toString());
        dto.setQuantity(item.getQuantity());
        dto.setAidPackageId(item.getAidPackage().getId().toString());
        dto.setResourceId(item.getResource().getId().toString());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }
}