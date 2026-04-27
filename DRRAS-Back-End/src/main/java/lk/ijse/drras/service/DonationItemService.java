package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonationItemDTO;

import java.util.List;

public interface DonationItemService {

    DonationItemDTO createDonationItem(DonationItemDTO dto);

    DonationItemDTO updateDonationItem(String id, DonationItemDTO dto);

    DonationItemDTO getDonationItemById(String id);

    List<DonationItemDTO> getAllDonationItems();

    void deleteDonationItem(String id);
}