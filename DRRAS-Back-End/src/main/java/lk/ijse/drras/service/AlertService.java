package lk.ijse.drras.service;

import lk.ijse.drras.dto.AlertDTO;

import java.util.List;
import java.util.UUID;

public interface AlertService {

    AlertDTO createAlert(AlertDTO dto);

    AlertDTO updateAlert(UUID id, AlertDTO dto);

    AlertDTO getAlertById(UUID id);

    List<AlertDTO> getAllAlerts();

    List<AlertDTO> getActiveAlerts();

    void deleteAlert(UUID id);
}