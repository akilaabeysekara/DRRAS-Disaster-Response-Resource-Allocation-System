package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.aidpackageitem.*;

import java.util.List;

public interface AidPackageItemService {

    //Create new aid package item
    AidPackageItemResponseDTO create(AidPackageItemCreateDTO dto);

    //Update item
    AidPackageItemResponseDTO update(String id, AidPackageItemUpdateDTO dto);

    //Get item by id
    AidPackageItemResponseDTO getById(String id);

    //Get all items
    List<AidPackageItemResponseDTO> getAll();

    //Delete item
    void delete(String id);

    //Get items of a package
    List<AidPackageItemResponseDTO> getByAidPackage(String aidPackageId);

}