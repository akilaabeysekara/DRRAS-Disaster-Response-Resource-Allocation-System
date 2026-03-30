package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.shelterresident.*;

import java.util.List;

public interface ShelterResidentService {

    //Create new shelter resident
    ShelterResidentResponseDTO createShelterResident(ShelterResidentCreateDTO dto);

    //Update resident checkout time
    ShelterResidentResponseDTO updateShelterResident(ShelterResidentUpdateDTO dto);

    //Get resident by id
    ShelterResidentResponseDTO getShelterResidentById(String id);

    //Get all residents
    List<ShelterResidentResponseDTO> getAllShelterResidents();

    //Delete resident
    void deleteShelterResident(String id);

}