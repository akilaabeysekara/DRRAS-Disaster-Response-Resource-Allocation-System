package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.shelter.ShelterCreateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterUpdateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterResponseDTO;

import java.util.List;

public interface ShelterService {

    //Create shelter
    ShelterResponseDTO createShelter(ShelterCreateDTO dto);

    //Update shelter
    ShelterResponseDTO updateShelter(ShelterUpdateDTO dto);

    //Get shelter by id
    ShelterResponseDTO getShelter(String id);

    //Get all shelters
    List<ShelterResponseDTO> getAllShelters();

    //Delete shelter
    void deleteShelter(String id);
}