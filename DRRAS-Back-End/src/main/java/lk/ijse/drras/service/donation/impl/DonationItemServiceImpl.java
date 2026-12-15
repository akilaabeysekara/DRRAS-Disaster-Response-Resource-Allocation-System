package lk.ijse.drras.service.donation.impl;

import lk.ijse.drras.dto.donation.DonationItemDTO;
import lk.ijse.drras.entity.donation.Donation;
import lk.ijse.drras.entity.donation.DonationItem;
import lk.ijse.drras.entity.inventory.Inventory;
import lk.ijse.drras.entity.Resource;
import lk.ijse.drras.enums.donation.DonationStatus;
import lk.ijse.drras.enums.donation.DonationType;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.donation.DonationItemRepository;
import lk.ijse.drras.repository.donation.DonationRepository;
import lk.ijse.drras.repository.inventory.InventoryRepository;
import lk.ijse.drras.repository.ResourceRepository;
import lk.ijse.drras.service.donation.DonationItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class DonationItemServiceImpl implements DonationItemService {

    private final DonationItemRepository donationItemRepository;
    private final DonationRepository donationRepository;
    private final ResourceRepository resourceRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public DonationItemDTO createDonationItem(DonationItemDTO dto) {
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            throw new CustomException("Quantity must be greater than zero");
        }
        Donation donation = openGoodsDonation(dto.getDonationId());
        Resource resource = resourceRepository.findById(UUID.fromString(dto.getResourceId()))
                .orElseThrow(() -> new CustomException("Resource not found"));

        DonationItem item = new DonationItem();
        item.setQuantity(dto.getQuantity());
        item.setDonation(donation);
        item.setResource(resource);
        item.setInventory(inventoryFor(dto.getInventoryId(), resource));
        return convertToDTO(donationItemRepository.save(item));
    }

    @Override
    @Transactional
    public DonationItemDTO updateDonationItem(UUID id, DonationItemDTO dto) {
        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));
        requirePending(item.getDonation());

        if (dto.getQuantity() != null) {
            if (dto.getQuantity() <= 0) {
                throw new CustomException("Quantity must be greater than zero");
            }
            item.setQuantity(dto.getQuantity());
        }

        if (dto.getDonationId() != null &&
                !dto.getDonationId().equals(item.getDonation().getId().toString())) {
            item.setDonation(openGoodsDonation(dto.getDonationId()));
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

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationItemDTO> pageDonationItems(Pageable pageable) {
        return PageResponse.of(donationItemRepository.findAll(pageable), this::convertToDTO);
    }

    //Delete
    @Override
    @Transactional
    public void deleteDonationItem(UUID id) {
        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));
        requirePending(item.getDonation());
        donationItemRepository.delete(item);
    }

    //Entity >>>> DTO
    private DonationItemDTO convertToDTO(DonationItem item) {

        DonationItemDTO dto = new DonationItemDTO();

        dto.setId(item.getId().toString());
        dto.setQuantity(item.getQuantity());
        dto.setDonationId(item.getDonation().getId().toString());
        dto.setResourceId(item.getResource().getId().toString());
        dto.setInventoryId(item.getInventory() == null ? null : item.getInventory().getId().toString());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }

    private Donation openGoodsDonation(String donationId) {
        Donation donation = donationRepository.findById(UUID.fromString(donationId))
                .orElseThrow(() -> new CustomException("Donation not found"));
        if (donation.getType() != DonationType.GOODS) {
            throw new CustomException("Physical items belong on a goods donation");
        }
        requirePending(donation);
        return donation;
    }

    private Inventory inventoryFor(String inventoryId, Resource resource) {
        if (inventoryId == null || inventoryId.isBlank()) {
            return null;
        }
        Inventory inventory = inventoryRepository.findById(UUID.fromString(inventoryId))
                .orElseThrow(() -> new CustomException("Inventory not found"));
        if (!inventory.getResource().getId().equals(resource.getId())) {
            throw new CustomException("Donated resource does not match the selected inventory");
        }
        return inventory;
    }

    private static void requirePending(Donation donation) {
        if (donation.getStatus() != DonationStatus.PENDING) {
            throw new CustomException("Donation items cannot change after verification");
        }
    }
}