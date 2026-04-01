package lk.ijse.drras.service.operation;

import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogCreateDTO;
import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogUpdateDTO;
import lk.ijse.drras.dto.operation.communicationlog.CommunicationLogResponseDTO;

import java.util.List;

public interface CommunicationLogService {

    //Create communication log
    CommunicationLogResponseDTO createCommunicationLog(CommunicationLogCreateDTO dto);

    //Update communication log
    CommunicationLogResponseDTO updateCommunicationLog(String id, CommunicationLogUpdateDTO dto);

    //Get communication log by id
    CommunicationLogResponseDTO getCommunicationLogById(String id);

    //Get all communication logs
    List<CommunicationLogResponseDTO> getAllCommunicationLogs();

    //Delete communication log
    void deleteCommunicationLog(String id);

}