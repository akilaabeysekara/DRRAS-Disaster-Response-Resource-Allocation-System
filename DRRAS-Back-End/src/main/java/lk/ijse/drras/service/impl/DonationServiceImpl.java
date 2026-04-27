package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.DonationDTO;
import lk.ijse.drras.entity.Donation;
import lk.ijse.drras.entity.Donor;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.repository.DonationRepository;
import lk.ijse.drras.repository.DonorRepository;
import lk.ijse.drras.service.DonationService;
import lk.ijse.drras.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final IdGenerator idGenerator;

    //Create donation
    @Override
    public DonationDTO createDonation(DonationDTO dto) {

        Donor donor = donorRepository.findById(dto.getDonorId())
                .orElseThrow(() -> new CustomException("Donor not found"));

        Donation donation = new Donation();
        donation.setId(idGenerator.generate("donations", "DON"));
        donation.setType(dto.getType());
        donation.setDonor(donor);

        Donation savedDonation = donationRepository.save(donation);

        return convertToDTO(savedDonation);
    }

    //Update donation
    @Override
    public DonationDTO updateDonation(String id, DonationDTO dto) {

        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation not found"));

        if (dto.getType() != null) {
            donation.setType(dto.getType());
        }

        if (dto.getDonorId() != null) {
            Donor donor = donorRepository.findById(dto.getDonorId())
                    .orElseThrow(() -> new CustomException("Donor not found"));
            donation.setDonor(donor);
        }

        Donation updatedDonation = donationRepository.save(donation);

        return convertToDTO(updatedDonation);
    }

    //Get donation by ID
    @Override
    public DonationDTO getDonationById(String id) {

        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation not found"));

        return convertToDTO(donation);
    }

    //Get all donations
    @Override
    public List<DonationDTO> getAllDonations() {

        return donationRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    //Delete donation
    @Override
    public void deleteDonation(String id) {

        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new CustomException("Donation not found"));

        donationRepository.delete(donation);
    }

    //Entity >>>> DTO
    private DonationDTO convertToDTO(Donation donation) {

        DonationDTO dto = new DonationDTO();

        dto.setId(donation.getId());
        dto.setType(donation.getType());
        dto.setDonorId(donation.getDonor().getId());

        return dto;
    }
}