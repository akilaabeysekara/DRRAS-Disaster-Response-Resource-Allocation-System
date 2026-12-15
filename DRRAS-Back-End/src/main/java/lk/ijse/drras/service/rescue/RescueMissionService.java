package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.RescueMissionDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface RescueMissionService {

    void saveRescueMission(RescueMissionDTO dto);

    void updateRescueMission(UUID id, RescueMissionDTO dto);

    void deleteRescueMission(UUID id);

    RescueMissionDTO getSelectedRescueMission(UUID id);

    List<RescueMissionDTO> getAllRescueMissions();

    PageResponse<RescueMissionDTO> pageRescueMissions(Pageable pageable);
}