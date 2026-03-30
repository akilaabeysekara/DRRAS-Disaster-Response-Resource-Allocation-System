package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.alert.*;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.user.User;
import lk.ijse.drras.mapper.disaster.AlertMapper;
import lk.ijse.drras.repository.disaster.AlertRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.disaster.DisasterZoneRepository;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.repository.user.UserRepository;
import lk.ijse.drras.service.disaster.AlertService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final DisasterZoneRepository disasterZoneRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final UserRepository userRepository;

    private final AlertMapper alertMapper;
    private final IdGenerator idGenerator;

    //Create alert
    @Override
    public AlertResponseDTO createAlert(AlertCreateDTO dto) {

        //Find disaster event
        DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new RuntimeException("DisasterEvent not found"));

        //Optional disaster zone
        DisasterZone disasterZone = null;
        if (dto.getDisasterZoneId() != null) {
            disasterZone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("DisasterZone not found"));
        }

        //Optional location
        GeoLocation location = null;
        if (dto.getLocationId() != null) {
            location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
        }

        //Find issuer user
        User user = userRepository.findById(dto.getIssuedByUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        //Map DTO -> Entity
        Alert alert = alertMapper.toEntity(dto, disasterEvent, disasterZone, location, user);

        //Generate id
        alert.setId(idGenerator.generate("alert", "ALT"));

        //Save alert
        alertRepository.save(alert);

        //Return response
        return alertMapper.toResponseDTO(alert);
    }


    //Update alert
    @Override
    public AlertResponseDTO updateAlert(String id, AlertUpdateDTO dto) {

        //Find existing alert
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        //Optional zone
        DisasterZone disasterZone = null;
        if (dto.getDisasterZoneId() != null) {
            disasterZone = disasterZoneRepository.findById(dto.getDisasterZoneId())
                    .orElseThrow(() -> new RuntimeException("DisasterZone not found"));
        }

        //Optional location
        GeoLocation location = null;
        if (dto.getLocationId() != null) {
            location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
        }

        //Update entity
        alertMapper.updateEntity(alert, dto, disasterZone, location);

        //Save update
        alertRepository.save(alert);

        return alertMapper.toResponseDTO(alert);
    }


    //Get alert by id
    @Override
    public AlertResponseDTO getAlertById(String id) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        return alertMapper.toResponseDTO(alert);
    }


    //Get all alerts
    @Override
    public List<AlertResponseDTO> getAllAlerts() {

        List<Alert> alerts = alertRepository.findAll();

        return alertMapper.toResponseDTOList(alerts);
    }


    //Delete alert
    @Override
    public void deleteAlert(String id) {

        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        alertRepository.delete(alert);
    }

}