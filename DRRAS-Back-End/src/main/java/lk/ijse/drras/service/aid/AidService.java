package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.aidpackage.AidPackageCreateDTO;
import lk.ijse.drras.dto.aid.aidpackage.AidPackageResponseDTO;

import java.util.List;

public interface AidService {

    AidPackageResponseDTO createAidPackage(AidPackageCreateDTO dto);

    List<AidPackageResponseDTO> getAllPackages();

    void distributeAid(String packageId,String recipientId);

}