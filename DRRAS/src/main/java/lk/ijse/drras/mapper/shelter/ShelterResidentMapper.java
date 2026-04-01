package lk.ijse.drras.mapper.shelter;

import lk.ijse.drras.dto.shelter.shelterresident.ShelterResidentInternalDTO;
import lk.ijse.drras.dto.shelter.shelterresident.ShelterResidentCreateDTO;
import lk.ijse.drras.dto.shelter.shelterresident.ShelterResidentUpdateDTO;
import lk.ijse.drras.dto.shelter.shelterresident.ShelterResidentResponseDTO;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.shelter.Shelter;
import lk.ijse.drras.entity.shelter.ShelterResident;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ShelterResidentMapper {

    // RequestDTO >>>> Entity
    public ShelterResident toEntity(ShelterResidentCreateDTO dto, Shelter shelter, Recipient recipient) {

        ShelterResident resident = new ShelterResident();

        resident.setCheckInTime(dto.getCheckInTime());
        resident.setCheckOutTime(dto.getCheckOutTime());
        resident.setShelter(shelter);
        resident.setRecipient(recipient);

        return resident;
    }

    // Entity >>>> ResponseDTO
    public ShelterResidentResponseDTO toResponseDTO(ShelterResident entity) {

        ShelterResidentResponseDTO dto = new ShelterResidentResponseDTO();

        dto.setId(entity.getId());
        dto.setCheckInTime(entity.getCheckInTime());
        dto.setCheckOutTime(entity.getCheckOutTime());

        if (entity.getShelter() != null) {
            dto.setShelterId(entity.getShelter().getId());
        }

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }

    // Entity >>>> DTO
    public ShelterResidentInternalDTO toDTO(ShelterResident entity) {

        ShelterResidentInternalDTO dto = new ShelterResidentInternalDTO();

        dto.setId(entity.getId());
        dto.setCheckInTime(entity.getCheckInTime());
        dto.setCheckOutTime(entity.getCheckOutTime());

        if (entity.getShelter() != null) {
            dto.setShelterId(entity.getShelter().getId());
        }

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(ShelterResident entity, ShelterResidentUpdateDTO dto) {

        if (dto.getCheckOutTime() != null) {
            entity.setCheckOutTime(dto.getCheckOutTime());
        }

    }

    // List<Entity> >>>> List<ResponseDTO>
    public List<ShelterResidentResponseDTO> toResponseDTOList(List<ShelterResident> entities) {

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());

    }
}