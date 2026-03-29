package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.alert.AlertCreateDTO;
import lk.ijse.drras.dto.disaster.alert.AlertInternalDTO;
import lk.ijse.drras.dto.disaster.alert.AlertResponseDTO;
import lk.ijse.drras.dto.disaster.alert.AlertUpdateDTO;
import lk.ijse.drras.entity.disaster.Alert;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AlertMapper {

    // CreateDTO >>>> Entity
    public Alert toEntity(AlertCreateDTO dto,
                          DisasterEvent disasterEvent,
                          DisasterZone disasterZone,
                          GeoLocation location,
                          User issuedBy) {

        Alert alert = new Alert();

        alert.setTitle(dto.getTitle());
        alert.setAlertType(dto.getAlertType());
        alert.setMessage(dto.getMessage());
        alert.setSeverity(dto.getSeverity());

        alert.setDisasterEvent(disasterEvent);
        alert.setDisasterZone(disasterZone);
        alert.setLocation(location);

        alert.setTargetArea(dto.getTargetArea());
        alert.setPublicAlert(dto.getPublicAlert());
        alert.setActive(dto.getActive());

        alert.setIssuedBy(issuedBy);
        alert.setIssuedAt(dto.getIssuedAt());
        alert.setExpiresAt(dto.getExpiresAt());

        return alert;
    }


    // Entity >>>> ResponseDTO
    public AlertResponseDTO toResponseDTO(Alert alert) {

        AlertResponseDTO dto = new AlertResponseDTO();

        dto.setId(alert.getId());
        dto.setTitle(alert.getTitle());
        dto.setAlertType(alert.getAlertType());
        dto.setMessage(alert.getMessage());
        dto.setSeverity(alert.getSeverity());

        if (alert.getDisasterEvent() != null)
            dto.setDisasterEventId(alert.getDisasterEvent().getId());

        if (alert.getDisasterZone() != null)
            dto.setDisasterZoneId(alert.getDisasterZone().getId());

        if (alert.getLocation() != null)
            dto.setLocationId(alert.getLocation().getId());

        dto.setTargetArea(alert.getTargetArea());

        dto.setPublicAlert(alert.getPublicAlert());
        dto.setActive(alert.getActive());

        if (alert.getIssuedBy() != null)
            dto.setIssuedByUserId(alert.getIssuedBy().getId());

        if (alert.getIssuedAt() != null)
            dto.setIssuedAt(alert.getIssuedAt().toString());

        if (alert.getExpiresAt() != null)
            dto.setExpiresAt(alert.getExpiresAt().toString());

        if (alert.getCreatedAt() != null)
            dto.setCreatedAt(alert.getCreatedAt().toString());

        if (alert.getUpdatedAt() != null)
            dto.setUpdatedAt(alert.getUpdatedAt().toString());

        return dto;
    }


    // Entity >>>> InternalDTO
    public AlertInternalDTO toInternalDTO(Alert alert) {

        AlertInternalDTO dto = new AlertInternalDTO();

        dto.setId(alert.getId());
        dto.setTitle(alert.getTitle());
        dto.setAlertType(alert.getAlertType());
        dto.setMessage(alert.getMessage());
        dto.setSeverity(alert.getSeverity());

        if (alert.getDisasterEvent() != null)
            dto.setDisasterEventId(alert.getDisasterEvent().getId());

        if (alert.getDisasterZone() != null)
            dto.setDisasterZoneId(alert.getDisasterZone().getId());

        if (alert.getLocation() != null)
            dto.setLocationId(alert.getLocation().getId());

        dto.setTargetArea(alert.getTargetArea());

        dto.setPublicAlert(alert.getPublicAlert());
        dto.setActive(alert.getActive());

        if (alert.getIssuedBy() != null)
            dto.setIssuedByUserId(alert.getIssuedBy().getId());

        dto.setIssuedAt(alert.getIssuedAt());
        dto.setExpiresAt(alert.getExpiresAt());

        return dto;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(Alert alert,
                             AlertUpdateDTO dto,
                             DisasterZone disasterZone,
                             GeoLocation location) {

        if (dto.getTitle() != null)
            alert.setTitle(dto.getTitle());

        if (dto.getAlertType() != null)
            alert.setAlertType(dto.getAlertType());

        if (dto.getMessage() != null)
            alert.setMessage(dto.getMessage());

        if (dto.getSeverity() != null)
            alert.setSeverity(dto.getSeverity());

        if (disasterZone != null)
            alert.setDisasterZone(disasterZone);

        if (location != null)
            alert.setLocation(location);

        if (dto.getTargetArea() != null)
            alert.setTargetArea(dto.getTargetArea());

        if (dto.getPublicAlert() != null)
            alert.setPublicAlert(dto.getPublicAlert());

        if (dto.getActive() != null)
            alert.setActive(dto.getActive());

        if (dto.getExpiresAt() != null)
            alert.setExpiresAt(dto.getExpiresAt());

    }


    // List<Entity> >>>> List<ResponseDTO>
    public List<AlertResponseDTO> toResponseDTOList(List<Alert> alerts) {
        return alerts.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}