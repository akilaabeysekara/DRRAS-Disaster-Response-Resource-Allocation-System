package lk.ijse.drras.service.operation;

import lk.ijse.drras.dto.operation.operationtask.OperationTaskCreateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskUpdateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskResponseDTO;

import java.util.List;

public interface OperationTaskService {

    //Create operation task
    OperationTaskResponseDTO createOperationTask(OperationTaskCreateDTO dto);

    //Update operation task
    OperationTaskResponseDTO updateOperationTask(OperationTaskUpdateDTO dto);

    //Get task by id
    OperationTaskResponseDTO getOperationTaskById(String id);

    //Get all tasks
    List<OperationTaskResponseDTO> getAllOperationTasks();

    //Delete task
    void deleteOperationTask(String id);

}