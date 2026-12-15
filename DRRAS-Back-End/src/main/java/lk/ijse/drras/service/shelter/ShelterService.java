package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.ShelterDTO;
import lk.ijse.drras.dto.shelter.ShelterEventDTO;
import lk.ijse.drras.enums.shelter.ShelterStatus;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ShelterService {

    ShelterDTO createShelter(ShelterDTO dto);

    ShelterDTO updateShelter(UUID id, ShelterDTO dto);

    ShelterDTO changeStatus(UUID id, ShelterStatus status);

    ShelterDTO getShelterById(UUID id);

    List<ShelterDTO> getAllShelters();

    PageResponse<ShelterDTO> pageShelters(Pageable pageable);

    List<ShelterDTO> getAvailableShelters(
            String district,
            String province,
            Integer people,
            Double latitude,
            Double longitude,
            Double radiusKm
    );

    List<ShelterEventDTO> getEvents(UUID id);

    void deleteShelter(UUID id);
}
