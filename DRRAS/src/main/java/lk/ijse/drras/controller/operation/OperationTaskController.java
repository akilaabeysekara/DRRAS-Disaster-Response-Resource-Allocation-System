package lk.ijse.drras.controller.operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskCreateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskUpdateDTO;
import lk.ijse.drras.dto.operation.operationtask.OperationTaskResponseDTO;
import lk.ijse.drras.service.operation.OperationTaskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/operation-tasks")
@RequiredArgsConstructor
public class OperationTaskController {

    private final OperationTaskService service;

    //Create operation task
    @PostMapping
    public OperationTaskResponseDTO create(
            @Valid @RequestBody OperationTaskCreateDTO dto
    ) {
        return service.createOperationTask(dto);
    }

    //Update operation task
    @PutMapping
    public OperationTaskResponseDTO update(
            @Valid @RequestBody OperationTaskUpdateDTO dto
    ) {
        return service.updateOperationTask(dto);
    }

    //Get task by id
    @GetMapping("/{id}")
    public OperationTaskResponseDTO getById(@PathVariable String id) {
        return service.getOperationTaskById(id);
    }

    //Get all tasks
    @GetMapping
    public List<OperationTaskResponseDTO> getAll() {
        return service.getAllOperationTasks();
    }

    //Delete task
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.deleteOperationTask(id);
    }
}