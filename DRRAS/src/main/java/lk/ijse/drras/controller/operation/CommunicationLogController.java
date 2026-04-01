package lk.ijse.drras.controller.operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.communicationlog.*;
import lk.ijse.drras.service.operation.CommunicationLogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/communication-logs")
@RequiredArgsConstructor
public class CommunicationLogController {

    private final CommunicationLogService service;

    //Create communication log
    @PostMapping
    public CommunicationLogResponseDTO create(
            @Valid @RequestBody CommunicationLogCreateDTO dto
    ){
        return service.createCommunicationLog(dto);
    }

    //Update communication log
    @PutMapping("/{id}")
    public CommunicationLogResponseDTO update(
            @PathVariable String id,
            @Valid @RequestBody CommunicationLogUpdateDTO dto
    ){
        return service.updateCommunicationLog(id, dto);
    }

    //Get communication log by id
    @GetMapping("/{id}")
    public CommunicationLogResponseDTO getById(
            @PathVariable String id
    ){
        return service.getCommunicationLogById(id);
    }

    //Get all communication logs
    @GetMapping
    public List<CommunicationLogResponseDTO> getAll(){
        return service.getAllCommunicationLogs();
    }

    //Delete communication log
    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable String id
    ){
        service.deleteCommunicationLog(id);
    }

}