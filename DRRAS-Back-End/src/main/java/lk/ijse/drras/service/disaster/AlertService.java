package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.AlertDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface AlertService {

    AlertDTO createAlert(AlertDTO dto);

    AlertDTO updateAlert(UUID id, AlertDTO dto);

    AlertDTO getAlertById(UUID id);

    List<AlertDTO> getAllAlerts();

    PageResponse<AlertDTO> pageAlerts(Pageable pageable);

    List<AlertDTO> getActiveAlerts();

    PageResponse<AlertDTO> pageActiveAlerts(Pageable pageable);

    void deleteAlert(UUID id);
}