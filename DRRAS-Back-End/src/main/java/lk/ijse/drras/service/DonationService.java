package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationDTO;

import java.util.List;
import java.util.UUID;

public interface DonationService {

    DonationDTO createDonation(DonationDTO dto);

    DonationDTO updateDonation(UUID id, DonationDTO dto);

    DonationDTO getDonationById(UUID id);

    List<DonationDTO> getAllDonations();

    void deleteDonation(UUID id);
}