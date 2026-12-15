package lk.ijse.drras.service.rescue;

import lk.ijse.drras.dto.rescue.RescueUpdateDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface RescueUpdateService {

    void saveRescueUpdate(RescueUpdateDTO dto);

    void updateRescueUpdate(UUID id, RescueUpdateDTO dto);

    void deleteRescueUpdate(UUID id);

    RescueUpdateDTO getSelectedRescueUpdate(UUID id);

    List<RescueUpdateDTO> getAllRescueUpdates();

    PageResponse<RescueUpdateDTO> pageRescueUpdates(Pageable pageable);

    List<RescueUpdateDTO> getUpdatesForMission(UUID missionId);
}