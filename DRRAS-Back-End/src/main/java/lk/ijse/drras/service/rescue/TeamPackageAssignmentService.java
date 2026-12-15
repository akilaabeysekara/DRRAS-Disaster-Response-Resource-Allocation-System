package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.TeamPackageAssignmentDTO;

import java.util.List;
import java.util.UUID;

public interface TeamPackageAssignmentService {

    TeamPackageAssignmentDTO assign(TeamPackageAssignmentDTO dto);

    TeamPackageAssignmentDTO updateStatus(UUID id, TeamPackageAssignmentDTO dto);

    TeamPackageAssignmentDTO getById(UUID id);

    List<TeamPackageAssignmentDTO> getAll();

    void delete(UUID id);
}
