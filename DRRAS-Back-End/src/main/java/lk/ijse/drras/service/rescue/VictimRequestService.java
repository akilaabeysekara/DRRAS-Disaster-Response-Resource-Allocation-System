package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.victimrequest.*;

import java.util.List;

public interface VictimRequestService {

    //Create new request
    VictimRequestResponseDTO create(VictimRequestCreateDTO dto);

    //Update request
    VictimRequestResponseDTO update(String id, VictimRequestUpdateDTO dto);

    //Get request by id
    VictimRequestResponseDTO getById(String id);

    //Get all requests
    List<VictimRequestResponseDTO> getAll();

    //Delete request
    void delete(String id);

}