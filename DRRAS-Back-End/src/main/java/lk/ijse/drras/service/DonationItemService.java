package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationItemDTO;

import java.util.List;
import java.util.UUID;

public interface DonationItemService {

    DonationItemDTO createDonationItem(DonationItemDTO dto);

    DonationItemDTO updateDonationItem(UUID id, DonationItemDTO dto);

    DonationItemDTO getDonationItemById(UUID id);

    List<DonationItemDTO> getAllDonationItems();

    void deleteDonationItem(UUID id);
}