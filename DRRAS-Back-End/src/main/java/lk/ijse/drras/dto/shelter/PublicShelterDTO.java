package lk.ijse.drras.dto.shelter;

import lk.ijse.drras.enums.shelter.ShelterStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PublicShelterDTO {

    private String id;
    private String name;
    private Integer capacity;
    private Integer currentOccupancy;
    private Integer availableCapacity;
    private String facilities;
    private ShelterStatus status;
    private String locationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PublicShelterDTO from(ShelterDTO shelter) {
        PublicShelterDTO dto = new PublicShelterDTO();
        dto.setId(shelter.getId());
        dto.setName(shelter.getName());
        dto.setCapacity(shelter.getCapacity());
        dto.setCurrentOccupancy(shelter.getCurrentOccupancy());
        dto.setAvailableCapacity(shelter.getAvailableCapacity());
        dto.setFacilities(shelter.getFacilities());
        dto.setStatus(shelter.getStatus());
        dto.setLocationId(shelter.getLocationId());
        dto.setCreatedAt(shelter.getCreatedAt());
        dto.setUpdatedAt(shelter.getUpdatedAt());
        return dto;
    }
}
