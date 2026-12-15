package lk.ijse.drras.service.donation;

import lk.ijse.drras.dto.donation.DonationDTO;
import lk.ijse.drras.dto.donation.DonationEventDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonationService {

    DonationDTO createDonation(DonationDTO dto);

    DonationDTO updateDonation(UUID id, DonationDTO dto);

    DonationDTO verifyDonation(UUID id);

    DonationDTO rejectDonation(UUID id);

    DonationDTO getDonationById(UUID id);

    List<DonationDTO> getAllDonations();

    PageResponse<DonationDTO> pageDonations(Pageable pageable);

    List<DonationEventDTO> getDonationHistory(UUID id);

    void deleteDonation(UUID id);
}