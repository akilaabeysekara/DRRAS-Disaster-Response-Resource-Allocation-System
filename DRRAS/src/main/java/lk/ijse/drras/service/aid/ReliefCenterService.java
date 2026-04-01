package lk.ijse.drras.service.aid;

import lk.ijse.drras.dto.aid.reliefcenter.*;

import java.util.List;

public interface ReliefCenterService {

    //Create new relief center
    ReliefCenterResponseDTO create(ReliefCenterCreateDTO dto);

    //Update relief center
    ReliefCenterResponseDTO update(String id, ReliefCenterUpdateDTO dto);

    //Get relief center by id
    ReliefCenterResponseDTO getById(String id);

    //Get all relief centers
    List<ReliefCenterResponseDTO> getAll();

    //Delete relief center
    void delete(String id);
}