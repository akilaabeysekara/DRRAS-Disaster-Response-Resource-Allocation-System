package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationDTO;
import lk.ijse.drras.dto.DonationEventDTO;

import java.util.List;
import java.util.UUID;

public interface DonationService {

    DonationDTO createDonation(DonationDTO dto);

    DonationDTO updateDonation(UUID id, DonationDTO dto);

    DonationDTO verifyDonation(UUID id);

    DonationDTO rejectDonation(UUID id);

    DonationDTO getDonationById(UUID id);

    List<DonationDTO> getAllDonations();

    List<DonationEventDTO> getDonationHistory(UUID id);

    void deleteDonation(UUID id);
}