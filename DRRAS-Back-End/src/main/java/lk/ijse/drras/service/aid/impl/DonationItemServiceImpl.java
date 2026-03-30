package lk.ijse.drras.service.aid.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.aid.donationitem.*;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.entity.aid.DonationItem;
import lk.ijse.drras.entity.resource.Resource;
import lk.ijse.drras.mapper.aid.DonationItemMapper;
import lk.ijse.drras.repository.aid.DonationItemRepository;
import lk.ijse.drras.repository.aid.DonationRepository;
import lk.ijse.drras.repository.resource.ResourceRepository;
import lk.ijse.drras.service.aid.DonationItemService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonationItemServiceImpl implements DonationItemService {

    private final DonationItemRepository donationItemRepository;
    private final DonationRepository donationRepository;
    private final ResourceRepository resourceRepository;

    private final DonationItemMapper mapper;
    private final IdGenerator idGenerator;

    //Create donation item
    @Override
    public DonationItemResponseDTO create(DonationItemCreateDTO dto) {

        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        //Generate ID
        String id = idGenerator.generate("donation_item","DIT");

        dto.setId(id);

        DonationItem entity = mapper.toEntity(dto, donation, resource);

        donationItemRepository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Update donation item
    @Override
    public DonationItemResponseDTO update(String id, DonationItemUpdateDTO dto) {

        DonationItem entity = donationItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation item not found"));

        Donation donation = donationRepository.findById(dto.getDonationId())
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        Resource resource = resourceRepository.findById(dto.getResourceId())
                .orElseThrow(() -> new RuntimeException("Resource not found"));

        mapper.updateEntity(dto, entity, donation, resource);

        donationItemRepository.save(entity);

        return mapper.toResponseDTO(entity);
    }

    //Delete donation item
    @Override
    public void delete(String id) {

        if(!donationItemRepository.existsById(id)){
            throw new RuntimeException("Donation item not found");
        }

        donationItemRepository.deleteById(id);
    }

    //Get donation item by id
    @Override
    public DonationItemResponseDTO getById(String id) {

        DonationItem entity = donationItemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation item not found"));

        return mapper.toResponseDTO(entity);
    }

    //Get all donation items
    @Override
    public List<DonationItemResponseDTO> getAll() {

        return mapper.toResponseDTOList(donationItemRepository.findAll());
    }

    //Get items by donation
    @Override
    public List<DonationItemResponseDTO> getByDonation(String donationId) {

        return mapper.toResponseDTOList(
                donationItemRepository.findByDonation_Id(donationId)
        );
    }
}