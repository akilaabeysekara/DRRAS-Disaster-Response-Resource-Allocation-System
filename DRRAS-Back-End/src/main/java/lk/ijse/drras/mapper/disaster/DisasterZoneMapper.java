package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.disasterzone.*;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DisasterZoneMapper {

    // CreateDTO >>>> Entity
    public DisasterZone toEntity(DisasterZoneCreateDTO dto) {

        if (dto == null) return null;

        DisasterZone zone = new DisasterZone();

        zone.setZoneName(dto.getZoneName());
        zone.setDescription(dto.getDescription());

        DisasterEvent event = new DisasterEvent();
        event.setId(dto.getDisasterEventId());
        zone.setDisasterEvent(event);

        GeoLocation location = new GeoLocation();
        location.setId(dto.getLocationId());
        zone.setLocation(location);

        return zone;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(DisasterZoneUpdateDTO dto, DisasterZone zone) {

        if (dto == null || zone == null) return;

        if (dto.getZoneName() != null) {
            zone.setZoneName(dto.getZoneName());
        }

        if (dto.getDescription() != null) {
            zone.setDescription(dto.getDescription());
        }

        if (dto.getDisasterEventId() != null) {
            DisasterEvent event = new DisasterEvent();
            event.setId(dto.getDisasterEventId());
            zone.setDisasterEvent(event);
        }

        if (dto.getLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getLocationId());
            zone.setLocation(location);
        }
    }

    // Entity >>>> ResponseDTO
    public DisasterZoneResponseDTO toResponseDTO(DisasterZone zone) {

        if (zone == null) return null;

        DisasterZoneResponseDTO dto = new DisasterZoneResponseDTO();

        dto.setId(zone.getId());
        dto.setZoneName(zone.getZoneName());
        dto.setDescription(zone.getDescription());

        if (zone.getDisasterEvent() != null) {
            dto.setDisasterEventId(zone.getDisasterEvent().getId());
        }

        if (zone.getLocation() != null) {
            dto.setLocationId(zone.getLocation().getId());
        }

        if (zone.getVictimRequests() != null) {
            dto.setVictimRequestCount(zone.getVictimRequests().size());
        }

        if (zone.getResourceRequests() != null) {
            dto.setResourceRequestCount(zone.getResourceRequests().size());
        }

        dto.setCreatedAt(zone.getCreatedAt());
        dto.setUpdatedAt(zone.getUpdatedAt());

        return dto;
    }

    // Entity >>>> InternalDTO
    public DisasterZoneInternalDTO toInternalDTO(DisasterZone zone) {

        if (zone == null) return null;

        DisasterZoneInternalDTO dto = new DisasterZoneInternalDTO();

        dto.setId(zone.getId());
        dto.setZoneName(zone.getZoneName());
        dto.setDescription(zone.getDescription());

        if (zone.getDisasterEvent() != null) {
            dto.setDisasterEventId(zone.getDisasterEvent().getId());
        }

        if (zone.getLocation() != null) {
            dto.setLocationId(zone.getLocation().getId());
        }

        if (zone.getVictimRequests() != null) {
            dto.setVictimRequestIds(
                    zone.getVictimRequests()
                            .stream()
                            .map(v -> v.getId())
                            .collect(Collectors.toList())
            );
        }

        if (zone.getResourceRequests() != null) {
            dto.setResourceRequestIds(
                    zone.getResourceRequests()
                            .stream()
                            .map(r -> r.getId())
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }

    // Entity List >>>> ResponseDTO List
    public List<DisasterZoneResponseDTO> toResponseDTOList(List<DisasterZone> zones) {

        if (zones == null) return List.of();

        return zones.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}