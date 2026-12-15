package lk.ijse.drras.service.victim;

import lk.ijse.drras.dto.victim.EmergencyRegistrationDTO;
import lk.ijse.drras.dto.victim.VictimRequestDTO;
import lk.ijse.drras.dto.victim.VictimRequestEventDTO;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.entity.victim.VictimRequest;
import lk.ijse.drras.enums.victim.RequestStatus;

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

    void recordStatusChange(VictimRequest request, RequestStatus previous, RequestStatus next, User actor);

    void deleteVictimRequest(UUID id);
}