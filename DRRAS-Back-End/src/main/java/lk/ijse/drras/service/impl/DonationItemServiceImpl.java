package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DonationItemDTO;
import lk.ijse.drras.entity.Donation;
import lk.ijse.drras.entity.DonationItem;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DonationItemRepository;
import lk.ijse.drras.repository.DonationRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.DonationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonationItemServiceImpl implements DonationItemService {

    private final DonationItemRepository donationItemRepository;
    private final DonationRepository donationRepository;
    private final ResourceRepository resourceRepository;

    //Create donation item
    @Override
    public DonationItemDTO createDonationItem(DonationItemDTO dto) {

        Donation donation = donationRepository.findById(UUID.fromString(dto.getDonationId()))
                .orElseThrow(() -> new CustomException("Donation not found"));

        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new CustomException("Resource not found"));

        DonationItem item = new DonationItem();

        item.setQuantity(dto.getQuantity());
        item.setDonation(donation);
        item.setResource(resource);

        DonationItem saved = donationItemRepository.save(item);

        return convertToDTO(saved);
    }

    //Update donation item
    @Override
    public DonationItemDTO updateDonationItem(UUID id, DonationItemDTO dto) {

        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));

        if (dto.getQuantity() != null) {
            item.setQuantity(dto.getQuantity());
        }

        if (dto.getDonationId() != null &&
                !dto.getDonationId().equals(item.getDonation().getId().toString())) {

            Donation donation = donationRepository.findById(UUID.fromString(dto.getDonationId()))
                    .orElseThrow(() -> new CustomException("Donation not found"));

            item.setDonation(donation);
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(item.getResource().getId().toString())) {

            Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                    .orElseThrow(() -> new CustomException("Resource not found"));

            item.setResource(resource);
        }

        DonationItem updated = donationItemRepository.save(item);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public DonationItemDTO getDonationItemById(UUID id) {

        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));

        return convertToDTO(item);
    }

    //Get all
    @Override
    public List<DonationItemDTO> getAllDonationItems() {

        return donationItemRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete
    @Override
    public void deleteDonationItem(UUID id) {

        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));

        donationItemRepository.delete(item);
    }

    //Entity >>>> DTO
    private DonationItemDTO convertToDTO(DonationItem item) {

        DonationItemDTO dto = new DonationItemDTO();

        dto.setId(item.getId().toString());
        dto.setQuantity(item.getQuantity());
        dto.setDonationId(item.getDonation().getId().toString());
        dto.setResourceId(item.getResource().getId().toString());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }
}