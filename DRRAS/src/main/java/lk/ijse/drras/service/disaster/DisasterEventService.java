package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.disasterevent.*;

import java.util.List;

public interface DisasterEventService {

    //Create disaster
    DisasterEventResponseDTO create(DisasterEventCreateDTO dto);

    //Update disaster
    DisasterEventResponseDTO update(DisasterEventUpdateDTO dto);

    //Get by id
    DisasterEventResponseDTO getById(String id);

    //Get all disasters
    List<DisasterEventResponseDTO> getAll();

    //Delete disaster
    void delete(String id);

}