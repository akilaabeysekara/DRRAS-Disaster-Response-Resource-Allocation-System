package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.AidPackageItemDTO;
import lk.ijse.drras.entity.AidPackage;
import lk.ijse.drras.entity.AidPackageItem;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.DistributionStatus;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.AidDistributionRepository;
import lk.ijse.drras.repository.AidPackageItemRepository;
import lk.ijse.drras.repository.AidPackageRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.AidPackageItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AidPackageItemServiceImpl implements AidPackageItemService {

    private final AidPackageItemRepository aidPackageItemRepository;
    private final AidPackageRepository aidPackageRepository;
    private final AidDistributionRepository aidDistributionRepository;
    private final ResourceRepository resourceRepository;

    private static final List<DistributionStatus> OPEN_DISTRIBUTIONS = List.of(
            DistributionStatus.ALLOCATED,
            DistributionStatus.DISPATCHED,
            DistributionStatus.DELIVERED
    );

    @Override
    @Transactional
    public AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto) {
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new CustomException("Quantity must be greater than zero");
        }
        AidPackage aidPackage = aidPackageRepository.findById(UUID.fromString(dto.getAidPackageId()))
                .orElseThrow(() -> new CustomException("Aid package not found"));
        requireEditable(aidPackage.getId());
        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new CustomException("Resource not found"));

        AidPackageItem item = new AidPackageItem();
        item.setQuantity(dto.getQuantity());
        item.setAidPackage(aidPackage);
        item.setResource(resource);
        return convertToDTO(aidPackageItemRepository.save(item));
    }

    @Override
    @Transactional
    public AidPackageItemDTO updateAidPackageItem(UUID id, AidPackageItemDTO dto) {
        AidPackageItem item = aidPackageItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package item not found"));
        requireEditable(item.getAidPackage().getId());

        if (dto.getQuantity() != null) {
            if (dto.getQuantity() <= 0) {
                throw new CustomException("Quantity must be greater than zero");
            }
            item.setQuantity(dto.getQuantity());
        }

        if (dto.getAidPackageId() != null &&
                !dto.getAidPackageId().equals(item.getAidPackage().getId().toString())) {
            AidPackage aidPackage = aidPackageRepository.findById(UUID.fromString(dto.getAidPackageId()))
                    .orElseThrow(() -> new CustomException("Aid package not found"));
            requireEditable(aidPackage.getId());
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
    @Transactional
    public void deleteAidPackageItem(UUID id) {
        AidPackageItem item = aidPackageItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Aid package item not found"));
        requireEditable(item.getAidPackage().getId());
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

    private void requireEditable(UUID packageId) {
        if (aidDistributionRepository.existsByAidPackage_IdAndStatusIn(packageId, OPEN_DISTRIBUTIONS)) {
            throw new CustomException("Aid package contents cannot change while a distribution is in progress");
        }
    }
}