package lk.ijse.drras.service.donation;

import lk.ijse.drras.dto.donation.DonationItemDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonationItemService {

    DonationItemDTO createDonationItem(DonationItemDTO dto);

    DonationItemDTO updateDonationItem(UUID id, DonationItemDTO dto);

    DonationItemDTO getDonationItemById(UUID id);

    List<DonationItemDTO> getAllDonationItems();

    PageResponse<DonationItemDTO> pageDonationItems(Pageable pageable);

    void deleteDonationItem(UUID id);
}