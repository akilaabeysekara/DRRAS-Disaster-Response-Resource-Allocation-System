package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.ShelterResidentDTO;
import lk.ijse.drras.dto.shelter.ShelterResidentEventDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ShelterResidentService {

    ShelterResidentDTO createShelterResident(ShelterResidentDTO dto);

    ShelterResidentDTO checkOut(UUID id);

    ShelterResidentDTO transfer(UUID id, UUID destinationShelterId);

    ShelterResidentDTO getShelterResidentById(UUID id);

    List<ShelterResidentDTO> search(UUID shelterId, UUID victimRequestId, Boolean activeOnly);

    PageResponse<ShelterResidentDTO> pageSearch(UUID shelterId, UUID victimRequestId, Boolean activeOnly, Pageable pageable);

    List<ShelterResidentEventDTO> getEvents(UUID id);

    void deleteShelterResident(UUID id);
}
