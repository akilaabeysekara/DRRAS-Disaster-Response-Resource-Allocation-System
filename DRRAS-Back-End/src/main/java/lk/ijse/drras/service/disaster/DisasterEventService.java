package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.DisasterEventDTO;
import lk.ijse.drras.dto.disaster.DisasterEventHistoryDTO;

import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface DisasterEventService {

    DisasterEventDTO createDisasterEvent(DisasterEventDTO dto);

    DisasterEventDTO updateDisasterEvent(UUID id, DisasterEventDTO dto);

    DisasterEventDTO getDisasterEventById(UUID id);

    List<DisasterEventDTO> getAllDisasterEvents();

    PageResponse<DisasterEventDTO> pageDisasterEvents(Pageable pageable);

    List<DisasterEventDTO> getActiveDisasterEvents();

    PageResponse<DisasterEventDTO> pageActiveDisasterEvents(Pageable pageable);

    List<DisasterEventHistoryDTO> getEvents(UUID id);

    void deleteDisasterEvent(UUID id);
}
