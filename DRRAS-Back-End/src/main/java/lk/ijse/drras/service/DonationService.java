package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationDTO;

import java.util.List;

public interface DonationService {

    DonationDTO createDonation(DonationDTO dto);

    DonationDTO updateDonation(String id, DonationDTO dto);

    DonationDTO getDonationById(String id);

    List<DonationDTO> getAllDonations();

    void deleteDonation(String id);
}