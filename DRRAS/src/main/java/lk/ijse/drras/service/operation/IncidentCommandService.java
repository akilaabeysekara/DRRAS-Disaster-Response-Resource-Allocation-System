package lk.ijse.drras.service.operation;

import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandCreateDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandResponseDTO;
import lk.ijse.drras.dto.operation.incidentcommand.IncidentCommandUpdateDTO;

import java.util.List;

public interface IncidentCommandService {

    //Create incident command
    IncidentCommandResponseDTO createIncidentCommand(IncidentCommandCreateDTO dto);

    //Update incident command
    IncidentCommandResponseDTO updateIncidentCommand(IncidentCommandUpdateDTO dto);

    //Get by id
    IncidentCommandResponseDTO getIncidentCommandById(String id);

    //Get all
    List<IncidentCommandResponseDTO> getAllIncidentCommands();

    //Delete
    void deleteIncidentCommand(String id);
}