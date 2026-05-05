package lk.ijse.drras.service;

import lk.ijse.drras.dto.ShelterDTO;

import java.util.List;

public interface ShelterService {

    ShelterDTO createShelter(ShelterDTO dto);

    ShelterDTO updateShelter(String id, ShelterDTO dto);

    ShelterDTO getShelterById(String id);

    List<ShelterDTO> getAllShelters();

    void deleteShelter(String id);
}