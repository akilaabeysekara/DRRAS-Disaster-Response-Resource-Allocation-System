package lk.ijse.drras.service.distribution.impl;

import lk.ijse.drras.dto.distribution.AidPackageItemDTO;
import lk.ijse.drras.entity.distribution.AidPackage;
import lk.ijse.drras.entity.distribution.AidPackageItem;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.distribution.AidDistributionRepository;
import lk.ijse.drras.repository.distribution.AidPackageItemRepository;
import lk.ijse.drras.repository.distribution.AidPackageRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.distribution.AidPackageItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class AidPackageItemServiceImpl implements AidPackageItemService {

    private final AidPackageItemRepository aidPackageItemRepository;
    private final AidPackageRepository aidPackageRepository;
    private final AidDistributionRepository aidDistributionRepository;
    private final ResourceRepository resourceRepository;

    @Override
    @Transactional
    public AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto) {
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new CustomException("Quantity must be greater than zero");
        }
        UUID packageId = UUID.fromString(dto.getAidPackageId());
        requireEditable(packageId);
        AidPackage aidPackage = aidPackageRepository.findById(packageId)
                .orElseThrow(() -> new CustomException("Aid package not found"));
        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new CustomException("Resource not found"));
        requireUniqueResource(packageId, resource.getId(), null);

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
        UUID currentPackageId = item.getAidPackage().getId();
        UUID targetPackageId = currentPackageId;
        if (dto.getAidPackageId() != null
                && !dto.getAidPackageId().equals(currentPackageId.toString())) {
            targetPackageId = UUID.fromString(dto.getAidPackageId());
        }
        requireEditable(currentPackageId, targetPackageId);

        if (dto.getQuantity() != null) {
            if (dto.getQuantity() <= 0) {
                throw new CustomException("Quantity must be greater than zero");
            }
            item.setQuantity(dto.getQuantity());
        }

        if (!targetPackageId.equals(currentPackageId)) {
            AidPackage aidPackage = aidPackageRepository.findById(targetPackageId)
                    .orElseThrow(() -> new CustomException("Aid package not found"));
            item.setAidPackage(aidPackage);
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(item.getResource().getId().toString())) {

            Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                    .orElseThrow(() -> new CustomException("Resource not found"));
            requireUniqueResource(targetPackageId, resource.getId(), item.getId());

            item.setResource(resource);
        } else {
            requireUniqueResource(targetPackageId, item.getResource().getId(), item.getId());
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

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AidPackageItemDTO> pageAidPackageItems(Pageable pageable) {
        return PageResponse.of(aidPackageItemRepository.findAll(pageable), this::convertToDTO);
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
        dto.setPackageName(item.getAidPackage().getName());
        dto.setPackageType(item.getAidPackage().getType() == null ? null : item.getAidPackage().getType().name());
        dto.setResourceId(item.getResource().getId().toString());
        dto.setResourceName(item.getResource().getName());
        dto.setResourceUnit(item.getResource().getUnit());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }

    private void requireUniqueResource(UUID packageId, UUID resourceId, UUID currentItemId) {
        aidPackageItemRepository.findByAidPackage_IdAndResource_Id(packageId, resourceId)
                .filter(existing -> currentItemId == null || !currentItemId.equals(existing.getId()))
                .ifPresent(existing -> {
                    throw new CustomException("This resource is already in the aid package. Update that line instead of adding it again.");
                });
    }

    private void requireEditable(UUID packageId) {
        requireEditable(packageId, packageId);
    }

    /**
     * Locks the package rows before the open-distribution rows. An empty
     * distribution lookup only takes a gap lock, and two of those do not
     * exclude each other. The package row serializes a content change with
     * allocation. Packages are locked in id order.
     */
    private void requireEditable(UUID first, UUID second) {
        List<UUID> packageIds = new ArrayList<>();
        packageIds.add(first);
        if (!first.equals(second)) {
            packageIds.add(second);
        }
        packageIds.sort(UUID::compareTo);
        for (UUID packageId : packageIds) {
            if (aidDistributionRepository.lockPackage(packageId).isEmpty()) {
                throw new CustomException("Aid package not found");
            }
        }
        for (UUID packageId : packageIds) {
            if (!aidDistributionRepository.lockOpenByPackage(packageId).isEmpty()) {
                throw new CustomException("Aid package contents cannot change while a distribution is in progress");
            }
        }
    }
}