package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.aidpackage.*;

import java.util.List;

public interface AidPackageService {

    //Create new aid package
    AidPackageResponseDTO create(AidPackageCreateDTO dto);

    //Update aid package
    AidPackageResponseDTO update(String id, AidPackageUpdateDTO dto);

    //Get single aid package
    AidPackageResponseDTO getById(String id);

    //Get all aid packages
    List<AidPackageResponseDTO> getAll();

    //Delete aid package
    void delete(String id);
}