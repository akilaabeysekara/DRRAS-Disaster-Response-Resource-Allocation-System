package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidPackageDTO;

import java.util.List;

public interface AidPackageService {

    AidPackageDTO createAidPackage(AidPackageDTO dto);

    AidPackageDTO updateAidPackage(String id, AidPackageDTO dto);

    AidPackageDTO getAidPackageById(String id);

    List<AidPackageDTO> getAllAidPackages();

    void deleteAidPackage(String id);
}