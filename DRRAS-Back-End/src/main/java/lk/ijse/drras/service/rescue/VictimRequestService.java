package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestCreateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestUpdateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestResponseDTO;

import java.util.List;

public interface VictimRequestService {

    VictimRequestResponseDTO createRequest(VictimRequestCreateDTO dto);

    VictimRequestResponseDTO updateRequest(String id, VictimRequestUpdateDTO dto);

    VictimRequestResponseDTO getRequestById(String id);

    List<VictimRequestResponseDTO> getAllRequests();

    List<VictimRequestResponseDTO> getPendingRequests();

    List<VictimRequestResponseDTO> getRequestsByDisaster(String disasterId);

    List<VictimRequestResponseDTO> getRequestsByTeam(String teamId);

    List<VictimRequestResponseDTO> getPriorityQueue();

    void deleteRequest(String id);

}