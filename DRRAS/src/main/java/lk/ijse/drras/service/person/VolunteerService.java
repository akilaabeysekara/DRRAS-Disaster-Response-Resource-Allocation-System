package lk.ijse.drras.service.person;

import lk.ijse.drras.dto.person.volunteer.*;

import java.util.List;

public interface VolunteerService {

    //Create volunteer
    VolunteerResponseDTO createVolunteer(VolunteerCreateDTO dto);

    //Update volunteer
    VolunteerResponseDTO updateVolunteer(String id, VolunteerUpdateDTO dto);

    //Get volunteer by id
    VolunteerResponseDTO getVolunteer(String id);

    //Get all volunteers
    List<VolunteerResponseDTO> getAllVolunteers();

    //Delete volunteer
    void deleteVolunteer(String id);

}