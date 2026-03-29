package lk.ijse.drras.mapper.aid;

import lk.ijse.drras.dto.aid.aidpackage.AidPackageCreateDTO;
import lk.ijse.drras.dto.aid.aidpackage.AidPackageUpdateDTO;
import lk.ijse.drras.dto.aid.aidpackage.AidPackageInternalDTO;
import lk.ijse.drras.dto.aid.aidpackage.AidPackageResponseDTO;
import lk.ijse.drras.entity.aid.AidPackage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AidPackageMapper {


// RequestDTO >>>> Entity

    public AidPackage toEntity(AidPackageCreateDTO dto) {

        AidPackage aidPackage = new AidPackage();

        aidPackage.setPackageName(dto.getPackageName());
        aidPackage.setDescription(dto.getDescription());

        return aidPackage;
    }


// Entity >>>> ResponseDTO

    public AidPackageResponseDTO toResponse(AidPackage aidPackage) {

        AidPackageResponseDTO dto = new AidPackageResponseDTO();

        dto.setId(aidPackage.getId());
        dto.setPackageName(aidPackage.getPackageName());
        dto.setDescription(aidPackage.getDescription());

        if (aidPackage.getItems() != null) {
            dto.setItemCount(aidPackage.getItems().size());
        } else {
            dto.setItemCount(0);
        }

        dto.setCreatedAt(aidPackage.getCreatedAt());
        dto.setUpdatedAt(aidPackage.getUpdatedAt());

        return dto;
    }


// Entity >>>> Internal DTO

    public AidPackageInternalDTO toDTO(AidPackage aidPackage) {

        AidPackageInternalDTO dto = new AidPackageInternalDTO();

        dto.setId(aidPackage.getId());
        dto.setPackageName(aidPackage.getPackageName());
        dto.setDescription(aidPackage.getDescription());

        return dto;
    }


// UpdateDTO >>>> Entity

    public void updateEntity(AidPackage aidPackage, AidPackageUpdateDTO dto) {

        if (dto.getPackageName() != null) {
            aidPackage.setPackageName(dto.getPackageName());
        }

        if (dto.getDescription() != null) {
            aidPackage.setDescription(dto.getDescription());
        }
    }


// List<Entity> >>>> List<ResponseDTO>

    public List<AidPackageResponseDTO> toResponseList(List<AidPackage> aidPackages) {

        return aidPackages.stream()
                .map(this::toResponse)
                .toList();
    }
}