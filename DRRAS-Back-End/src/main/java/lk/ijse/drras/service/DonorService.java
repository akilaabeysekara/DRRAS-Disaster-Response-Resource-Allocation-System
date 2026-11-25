package lk.ijse.drras.service;

import lk.ijse.drras.dto.DonorDTO;

import java.util.List;
import java.util.UUID;

public interface DonorService {

    DonorDTO createDonor(DonorDTO dto);

    DonorDTO updateDonor(UUID id, DonorDTO dto);

    DonorDTO getDonorById(UUID id);

    List<DonorDTO> getAllDonors();

    void deleteDonor(UUID id);
}