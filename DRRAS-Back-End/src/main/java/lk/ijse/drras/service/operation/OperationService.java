package lk.ijse.drras.service.operation;

import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandCreateDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandResponseDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskCreateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskResponseDTO;

import java.util.List;

public interface OperationService {

    IncidentCommandResponseDTO createCommand(IncidentCommandCreateDTO dto);

    OperationTaskResponseDTO createTask(OperationTaskCreateDTO dto);

    List<OperationTaskResponseDTO> getTasks();

}