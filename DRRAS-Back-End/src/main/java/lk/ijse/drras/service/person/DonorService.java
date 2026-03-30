package lk.ijse.drras.service.person;

import lk.ijse.drras.dto.person.donor.*;

import java.util.List;

public interface DonorService {

    //Create donor
    DonorResponseDTO createDonor(DonorCreateDTO dto);

    //Update donor
    DonorResponseDTO updateDonor(String id, DonorUpdateDTO dto);

    //Get donor by id
    DonorResponseDTO getDonor(String id);

    //Get all donors
    List<DonorResponseDTO> getAllDonors();

    //Delete donor
    void deleteDonor(String id);

}