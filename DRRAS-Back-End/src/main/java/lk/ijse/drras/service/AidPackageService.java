package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidPackageDTO;

import java.util.List;
import java.util.UUID;

public interface AidPackageService {

    AidPackageDTO createAidPackage(AidPackageDTO dto);

    AidPackageDTO updateAidPackage(UUID id, AidPackageDTO dto);

    AidPackageDTO getAidPackageById(UUID id);

    List<AidPackageDTO> getAllAidPackages();

    void deleteAidPackage(UUID id);
}