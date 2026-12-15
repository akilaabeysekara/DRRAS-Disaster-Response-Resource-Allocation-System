package lk.ijse.drras.service.distribution;

import lk.ijse.drras.dto.distribution.AidPackageDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AidPackageService {

    AidPackageDTO createAidPackage(AidPackageDTO dto);

    AidPackageDTO updateAidPackage(UUID id, AidPackageDTO dto);

    AidPackageDTO getAidPackageById(UUID id);

    List<AidPackageDTO> getAllAidPackages();

    PageResponse<AidPackageDTO> pageAidPackages(Pageable pageable);

    void deleteAidPackage(UUID id);
}