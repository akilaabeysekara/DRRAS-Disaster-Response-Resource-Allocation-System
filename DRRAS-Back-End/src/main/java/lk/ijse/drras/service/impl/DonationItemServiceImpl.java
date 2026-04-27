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
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonationItemServiceImpl implements DonationItemService {

    private final DonationItemRepository donationItemRepository;
    private final DonationRepository donationRepository;
    private final ResourceRepository resourceRepository;
    private final IdGenerator idGenerator;

    //Create donation item
    @Override
    public DonationItemDTO createDonationItem(DonationItemDTO dto) {

        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new CustomException("Donation not found"));

        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new CustomException("Resource not found"));

        DonationItem item = new DonationItem();

        item.setId(idGenerator.generate("donation_items", "DIT"));
        item.setQuantity(dto.getQuantity());
        item.setDonation(donation);
        item.setResource(resource);

        DonationItem saved = donationItemRepository.save(item);

        return convertToDTO(saved);
    }

    //Update donation item
    @Override
    public DonationItemDTO updateDonationItem(String id, DonationItemDTO dto) {

        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));

        if (dto.getQuantity() != null) {
            item.setQuantity(dto.getQuantity());
        }

        if (dto.getDonationId() != null &&
                !dto.getDonationId().equals(item.getDonation().getId())) {

            Donation donation = donationRepository.findById(dto.getDonationId())
                    .orElseThrow(() -> new CustomException("Donation not found"));

            item.setDonation(donation);
        }

        if (dto.getResourceId() != null &&
                !dto.getResourceId().equals(item.getResource().getId())) {

            Resource resource = resourceRepository.findById(dto.getResourceId())
                    .orElseThrow(() -> new CustomException("Resource not found"));

            item.setResource(resource);
        }

        DonationItem updated = donationItemRepository.save(item);

        return convertToDTO(updated);
    }

    //Get by ID
    @Override
    public DonationItemDTO getDonationItemById(String id) {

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
    public void deleteDonationItem(String id) {

        DonationItem item = donationItemRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation item not found"));

        donationItemRepository.delete(item);
    }

    //Entity >>>> DTO
    private DonationItemDTO convertToDTO(DonationItem item) {

        DonationItemDTO dto = new DonationItemDTO();

        dto.setId(item.getId());
        dto.setQuantity(item.getQuantity());
        dto.setDonationId(item.getDonation().getId());
        dto.setResourceId(item.getResource().getId());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }
}