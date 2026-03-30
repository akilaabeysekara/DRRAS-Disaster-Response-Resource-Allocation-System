package lk.ijse.drras.controller.operation;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.operation.incidentcommand.*;
import lk.ijse.drras.service.operation.IncidentCommandService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incident-commands")
@RequiredArgsConstructor
public class IncidentCommandController {

    private final IncidentCommandService service;


    //Create incident command
    @PostMapping
    public IncidentCommandResponseDTO create(
            @Valid @RequestBody IncidentCommandCreateDTO dto
    ) {
        return service.createIncidentCommand(dto);
    }


    //Update incident command
    @PutMapping
    public IncidentCommandResponseDTO update(
            @Valid @RequestBody IncidentCommandUpdateDTO dto
    ) {
        return service.updateIncidentCommand(dto);
    }


    //Get by id
    @GetMapping("/{id}")
    public IncidentCommandResponseDTO getById(@PathVariable String id) {
        return service.getIncidentCommandById(id);
    }


    //Get all
    @GetMapping
    public List<IncidentCommandResponseDTO> getAll() {
        return service.getAllIncidentCommands();
    }


    //Delete
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.deleteIncidentCommand(id);
    }
}