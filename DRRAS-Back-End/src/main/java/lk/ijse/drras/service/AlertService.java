package lk.ijse.drras.service;

import lk.ijse.drras.dto.AlertDTO;

import java.util.List;

public interface AlertService {

    AlertDTO createAlert(AlertDTO dto);

    AlertDTO updateAlert(String id, AlertDTO dto);

    AlertDTO getAlertById(String id);

    List<AlertDTO> getAllAlerts();

    List<AlertDTO> getActiveAlerts();

    void deleteAlert(String id);
}