package lk.ijse.drras.service;

import lk.ijse.drras.dto.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.VictimRequestDTO;
import lk.ijse.drras.dto.VictimRequestEventDTO;

import java.util.List;
import java.util.UUID;

public interface VictimRequestService {

    VictimRequestDTO createVictimRequest(VictimRequestDTO dto);

    VictimRequestDTO registerEmergency(EmergencyRegistrationDTO dto);

    VictimRequestDTO updateVictimRequest(UUID id, VictimRequestDTO dto);

    VictimRequestDTO getVictimRequestById(UUID id);

    List<VictimRequestDTO> getAllVictimRequests();

    List<VictimRequestDTO> getOpenVictimRequestsByPriority();

    List<VictimRequestDTO> getLocatedVictimRequests();

    List<VictimRequestEventDTO> getEvents(UUID id);

    void deleteVictimRequest(UUID id);
}