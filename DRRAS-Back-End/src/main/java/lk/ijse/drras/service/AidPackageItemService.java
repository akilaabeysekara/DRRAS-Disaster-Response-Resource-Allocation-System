package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidPackageItemDTO;

import java.util.List;
import java.util.UUID;

public interface AidPackageItemService {

    AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto);

    AidPackageItemDTO updateAidPackageItem(UUID id, AidPackageItemDTO dto);

    AidPackageItemDTO getAidPackageItemById(UUID id);

    List<AidPackageItemDTO> getAllAidPackageItems();

    void deleteAidPackageItem(UUID id);
}