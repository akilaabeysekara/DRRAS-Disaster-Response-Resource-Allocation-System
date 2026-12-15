package lk.ijse.drras.service.donation;

import lk.ijse.drras.dto.donation.DonorDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface DonorService {

    DonorDTO createDonor(DonorDTO dto);

    DonorDTO currentDonor();

    DonorDTO updateDonor(UUID id, DonorDTO dto);

    DonorDTO getDonorById(UUID id);

    List<DonorDTO> getAllDonors();

    PageResponse<DonorDTO> pageDonors(Pageable pageable);

    void deleteDonor(UUID id);
}