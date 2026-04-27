package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonorDTO;

import java.util.List;

public interface DonorService {

    DonorDTO createDonor(DonorDTO dto);

    DonorDTO updateDonor(String id, DonorDTO dto);

    DonorDTO getDonorById(String id);

    List<DonorDTO> getAllDonors();

    void deleteDonor(String id);
}