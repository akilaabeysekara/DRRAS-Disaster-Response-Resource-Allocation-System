package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.alert.*;

import java.util.List;

public interface AlertService {

    //Create new alert
    AlertResponseDTO createAlert(AlertCreateDTO dto);

    //Update alert
    AlertResponseDTO updateAlert(String id, AlertUpdateDTO dto);

    //Get alert by id
    AlertResponseDTO getAlertById(String id);

    //Get all alerts
    List<AlertResponseDTO> getAllAlerts();

    //Delete alert
    void deleteAlert(String id);

}