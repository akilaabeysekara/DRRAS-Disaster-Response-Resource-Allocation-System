package lk.ijse.drras.service.aid.impl;

import lk.ijse.drras.dto.aid.donation.*;
import lk.ijse.drras.entity.aid.Donation;
import lk.ijse.drras.mapper.aid.DonationMapper;
import lk.ijse.drras.repository.aid.DonationRepository;
import lk.ijse.drras.service.aid.DonationService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final DonationMapper donationMapper;
    private final IdGenerator idGenerator;


    //Create donation
    @Override
    public DonationResponseDTO createDonation(DonationCreateDTO dto) {

        //Map DTO to entity
        Donation donation = donationMapper.toEntity(dto);

        //Generate ID
        donation.setId(idGenerator.generate("donation", "DNA"));

        //Save donation
        Donation saved = donationRepository.save(donation);

        //Return response
        return donationMapper.toResponse(saved);
    }


    //Update donation
    @Override
    public DonationResponseDTO updateDonation(DonationUpdateDTO dto) {

        //Find donation
        Donation donation = donationRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        //Update entity fields
        donationMapper.updateEntity(donation, dto);

        //Save updated donation
        Donation updated = donationRepository.save(donation);

        return donationMapper.toResponse(updated);
    }


    //Get donation by id
    @Override
    public DonationResponseDTO getDonation(String id) {

        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        return donationMapper.toResponse(donation);
    }


    //Get all donations
    @Override
    public List<DonationResponseDTO> getAllDonations() {

        List<Donation> donations = donationRepository.findAll();

        return donationMapper.toResponseList(donations);
    }


    //Delete donation
    @Override
    public void deleteDonation(String id) {

        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donation not found"));

        donationRepository.delete(donation);
    }
}