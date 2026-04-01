package lk.ijse.drras.service;

import lk.ijse.drras.dto.VictimRequestDTO;

import java.util.List;

public interface VictimRequestService {

    VictimRequestDTO createVictimRequest(VictimRequestDTO dto);

    VictimRequestDTO updateVictimRequest(String id, VictimRequestDTO dto);

    VictimRequestDTO getVictimRequestById(String id);

    List<VictimRequestDTO> getAllVictimRequests();

    void deleteVictimRequest(String id);
}