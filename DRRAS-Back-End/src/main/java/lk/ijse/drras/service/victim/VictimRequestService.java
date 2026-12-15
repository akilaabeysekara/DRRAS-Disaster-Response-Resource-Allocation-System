package lk.ijse.drras.service.victim;

import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;

import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface VictimRequestService {

    VictimRequestDTO createVictimRequest(VictimRequestDTO dto);

    VictimRequestDTO registerEmergency(EmergencyRegistrationDTO dto);

    VictimRequestDTO updateVictimRequest(UUID id, VictimRequestDTO dto);

    VictimRequestDTO getVictimRequestById(UUID id);

    List<VictimRequestDTO> getAllVictimRequests();

    PageResponse<VictimRequestDTO> pageVictimRequests(Pageable pageable);

    List<VictimRequestDTO> getOpenVictimRequestsByPriority();

    List<VictimRequestDTO> getLocatedVictimRequests();

    List<VictimRequestEventDTO> getEvents(UUID id);

    void deleteVictimRequest(UUID id);
}