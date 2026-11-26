package lk.ijse.drras.service;

import lk.ijse.drras.dto.VictimRequestDTO;

import java.util.List;
import java.util.UUID;

public interface VictimRequestService {

    VictimRequestDTO createVictimRequest(VictimRequestDTO dto);

    VictimRequestDTO updateVictimRequest(UUID id, VictimRequestDTO dto);

    VictimRequestDTO getVictimRequestById(UUID id);

    List<VictimRequestDTO> getAllVictimRequests();

    List<VictimRequestDTO> getOpenVictimRequestsByPriority();

    void deleteVictimRequest(UUID id);
}