package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.victimrescuerecord.*;

import java.util.List;

public interface VictimRescueRecordService {

    //Create rescue record
    VictimRescueRecordResponseDTO create(VictimRescueRecordCreateDTO dto);

    //Update rescue record
    VictimRescueRecordResponseDTO update(VictimRescueRecordUpdateDTO dto);

    //Get record by ID
    VictimRescueRecordResponseDTO getById(String id);

    //Get all records
    List<VictimRescueRecordResponseDTO> getAll();

    //Delete record
    void delete(String id);
}