package lk.ijse.drras.service;

import lk.ijse.drras.dto.ShelterResidentDTO;

import java.util.List;

public interface ShelterResidentService {

    ShelterResidentDTO createShelterResident(ShelterResidentDTO dto);

    ShelterResidentDTO getShelterResidentById(String id);

    List<ShelterResidentDTO> getAllShelterResidents();

    void deleteShelterResident(String id);
}