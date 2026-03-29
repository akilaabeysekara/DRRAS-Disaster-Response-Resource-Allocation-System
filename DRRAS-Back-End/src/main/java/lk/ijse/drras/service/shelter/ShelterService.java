package lk.ijse.drras.service.shelter;

import lk.ijse.drras.dto.shelter.shelter.ShelterCreateDTO;
import lk.ijse.drras.dto.shelter.shelter.ShelterResponseDTO;

import java.util.List;

public interface ShelterService {

    ShelterResponseDTO createShelter(ShelterCreateDTO dto);

    List<ShelterResponseDTO> getAllShelters();

    void checkInResident(String shelterId,String recipientId);

}