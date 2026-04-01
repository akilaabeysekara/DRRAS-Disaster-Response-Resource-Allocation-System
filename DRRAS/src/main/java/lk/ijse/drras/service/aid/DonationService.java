package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.donation.*;

import java.util.List;

public interface DonationService {

    //Create donation
    DonationResponseDTO createDonation(DonationCreateDTO dto);

    //Update donation
    DonationResponseDTO updateDonation(DonationUpdateDTO dto);

    //Get one donation
    DonationResponseDTO getDonation(String id);

    //Get all donations
    List<DonationResponseDTO> getAllDonations();

    //Delete donation
    void deleteDonation(String id);
}