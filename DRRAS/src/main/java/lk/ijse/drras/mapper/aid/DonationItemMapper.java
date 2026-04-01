package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.donationitem.DonationItemCreateDTO;
import lk.ijse.drras.dto.aid.donationitem.DonationItemUpdateDTO;
import lk.ijse.drras.dto.aid.donationitem.DonationItemResponseDTO;
import lk.ijse.drras.dto.aid.donationitem.DonationItemInternalDTO;
import lk.ijse.drras.entity.aid.DonationItem;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.resource.Resource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DonationItemMapper {

    // CreateDTO >>>> Entity
    public DonationItem toEntity(DonationItemCreateDTO dto, Donation donation, Resource resource) {

        if (dto == null) return null;

        DonationItem entity = new DonationItem();

        entity.setId(dto.getId());
        entity.setQuantity(dto.getQuantity());
        entity.setUnit(dto.getUnit());

        entity.setDonation(donation);
        entity.setResource(resource);

        return entity;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(DonationItemUpdateDTO dto, DonationItem entity, Donation donation, Resource resource) {

        if (dto == null || entity == null) return;

        entity.setQuantity(dto.getQuantity());
        entity.setUnit(dto.getUnit());

        entity.setDonation(donation);
        entity.setResource(resource);
    }

    // Entity >>>> ResponseDTO
    public DonationItemResponseDTO toResponseDTO(DonationItem entity) {

        if (entity == null) return null;

        DonationItemResponseDTO dto = new DonationItemResponseDTO();

        dto.setId(entity.getId());

        if (entity.getDonation() != null) {
            dto.setDonationId(entity.getDonation().getId());
        }

        if (entity.getResource() != null) {
            dto.setResourceId(entity.getResource().getId());
            dto.setResourceName(entity.getResource().getResourceName());
            dto.setResourceType(entity.getResource().getResourceType());
        }

        dto.setQuantity(entity.getQuantity());
        dto.setUnit(entity.getUnit());

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt());
        }

        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt());
        }

        return dto;
    }

    // Entity >>>> InternalDTO
    public DonationItemInternalDTO toInternalDTO(DonationItem entity) {

        if (entity == null) return null;

        DonationItemInternalDTO dto = new DonationItemInternalDTO();

        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setUnit(entity.getUnit());

        if (entity.getDonation() != null) {
            dto.setDonationId(entity.getDonation().getId());
        }

        if (entity.getResource() != null) {
            dto.setResourceId(entity.getResource().getId());
        }

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<DonationItemResponseDTO> toResponseDTOList(List<DonationItem> entities) {

        if (entities == null) return null;

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> InternalDTO List
    public List<DonationItemInternalDTO> toInternalDTOList(List<DonationItem> entities) {

        if (entities == null) return null;

        return entities.stream()
                .map(this::toInternalDTO)
                .collect(Collectors.toList());
    }
}