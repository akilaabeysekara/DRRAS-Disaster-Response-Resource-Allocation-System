package lk.ijse.drras.service;

import lk.ijse.drras.dto.ShelterResidentDTO;
import lk.ijse.drras.dto.ShelterResidentEventDTO;

import java.util.List;
import java.util.UUID;

public interface ShelterResidentService {

    ShelterResidentDTO createShelterResident(ShelterResidentDTO dto);

    ShelterResidentDTO checkOut(UUID id);

    ShelterResidentDTO transfer(UUID id, UUID destinationShelterId);

    ShelterResidentDTO getShelterResidentById(UUID id);

    List<ShelterResidentDTO> search(UUID shelterId, UUID victimRequestId, Boolean activeOnly);

    List<ShelterResidentEventDTO> getEvents(UUID id);

    void deleteShelterResident(UUID id);
}
