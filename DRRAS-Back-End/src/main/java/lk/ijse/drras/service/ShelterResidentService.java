package lk.ijse.drras.service;

import lk.ijse.drras.dto.ShelterResidentDTO;

import java.util.List;
import java.util.UUID;

public interface ShelterResidentService {

    ShelterResidentDTO createShelterResident(ShelterResidentDTO dto);

    ShelterResidentDTO getShelterResidentById(UUID id);

    List<ShelterResidentDTO> getAllShelterResidents();

    void deleteShelterResident(UUID id);
}