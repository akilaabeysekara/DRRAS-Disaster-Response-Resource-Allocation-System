package lk.ijse.drras.service;

import lk.ijse.drras.dto.ShelterDTO;

import java.util.List;
import java.util.UUID;

public interface ShelterService {

    ShelterDTO createShelter(ShelterDTO dto);

    ShelterDTO updateShelter(UUID id, ShelterDTO dto);

    ShelterDTO getShelterById(UUID id);

    List<ShelterDTO> getAllShelters();

    void deleteShelter(UUID id);
}