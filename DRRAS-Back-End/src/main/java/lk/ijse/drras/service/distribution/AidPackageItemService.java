package lk.ijse.drras.service.distribution;

import lk.ijse.drras.dto.distribution.AidPackageItemDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AidPackageItemService {

    AidPackageItemDTO createAidPackageItem(AidPackageItemDTO dto);

    AidPackageItemDTO updateAidPackageItem(UUID id, AidPackageItemDTO dto);

    AidPackageItemDTO getAidPackageItemById(UUID id);

    List<AidPackageItemDTO> getAllAidPackageItems();

    PageResponse<AidPackageItemDTO> pageAidPackageItems(Pageable pageable);

    void deleteAidPackageItem(UUID id);
}