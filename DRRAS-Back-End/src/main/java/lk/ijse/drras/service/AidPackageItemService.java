package lk.ijse.drras.service;

import lk.ijse.drras.dto.AidPackageItemDTO;

import java.util.List;

public interface AidPackageItemService {

    AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto);

    AidPackageItemDTO updateAidPackageItem(String id, AidPackageItemDTO dto);

    AidPackageItemDTO getAidPackageItemById(String id);

    List<AidPackageItemDTO> getAllAidPackageItems();

    void deleteAidPackageItem(String id);
}