package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.donationitem.*;

import java.util.List;

public interface DonationItemService {

    //Create donation item
    DonationItemResponseDTO create(DonationItemCreateDTO dto);

    //Update donation item
    DonationItemResponseDTO update(String id, DonationItemUpdateDTO dto);

    //Delete donation item
    void delete(String id);

    //Get donation item by id
    DonationItemResponseDTO getById(String id);

    //Get all donation items
    List<DonationItemResponseDTO> getAll();

    //Get items by donation
    List<DonationItemResponseDTO> getByDonation(String donationId);

}