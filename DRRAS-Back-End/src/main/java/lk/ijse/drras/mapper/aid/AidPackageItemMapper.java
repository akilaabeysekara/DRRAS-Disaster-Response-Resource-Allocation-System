package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.aidpackageitem.*;
import lk.ijse.drras.entity.aid.AidPackageItem;
import lk.ijse.drras.entity.aid.AidPackage;
import lk.ijse.drras.entity.resource.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AidPackageItemMapper {

    // CreateDTO >>>> Entity
    public AidPackageItem toEntity(AidPackageItemCreateDTO dto) {

        if (dto == null) return null;

        AidPackageItem item = new AidPackageItem();

        item.setQuantity(dto.getQuantity());

        AidPackage aidPackage = new AidPackage();
        aidPackage.setId(dto.getAidPackageId());
        item.setAidPackage(aidPackage);

        Resource resource = new Resource();
        resource.setId(dto.getResourceId());
        item.setResource(resource);

        return item;
    }

    // Entity >>>> ResponseDTO
    public AidPackageItemResponseDTO toResponseDTO(AidPackageItem entity) {

        if (entity == null) return null;

        AidPackageItemResponseDTO dto = new AidPackageItemResponseDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());

        if (entity.getAidPackage() != null) {
            dto.setAidPackageId(entity.getAidPackage().getId());
        }

        if (entity.getResource() != null) {
            dto.setResourceId(entity.getResource().getId());
        }

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().toString());
        }

        return dto;
    }

    // Entity >>>> InternalDTO
    public AidPackageItemInternalDTO toInternalDTO(AidPackageItem entity) {

        if (entity == null) return null;

        AidPackageItemInternalDTO dto = new AidPackageItemInternalDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());

        if (entity.getAidPackage() != null) {
            dto.setAidPackageId(entity.getAidPackage().getId());
        }

        if (entity.getResource() != null) {
            dto.setResourceId(entity.getResource().getId());
        }

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(AidPackageItemUpdateDTO dto, AidPackageItem entity) {

        if (dto == null || entity == null) return;

        if (dto.getQuantity() != null) {
            entity.setQuantity(dto.getQuantity());
        }

        if (dto.getResourceId() != null) {
            Resource resource = new Resource();
            resource.setId(dto.getResourceId());
            entity.setResource(resource);
        }
    }

    // Entity List >>>> ResponseDTO List
    public List<AidPackageItemResponseDTO> toResponseDTOList(List<AidPackageItem> entities) {

        if (entities == null) return null;

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> InternalDTO List
    public List<AidPackageItemInternalDTO> toInternalDTOList(List<AidPackageItem> entities) {

        if (entities == null) return null;

        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }
}