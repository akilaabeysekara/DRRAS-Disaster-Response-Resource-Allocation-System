package lk.ijse.drras.mapper.rescue;

import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestInternalDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestCreateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestUpdateDTO;
import lk.ijse.drras.dto.rescue.victimrequest.VictimRequestResponseDTO;

import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterZone;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.entity.person.Recipient;
import lk.ijse.drras.entity.rescue.RescueTeam;
import lk.ijse.drras.entity.rescue.VictimRequest;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class VictimRequestMapper {


    // RequestDTO >>>> Entity
    public VictimRequest toEntity(VictimRequestCreateDTO dto) {

        VictimRequest entity = new VictimRequest();

        entity.setEmergencyType(dto.getEmergencyType());
        entity.setDescription(dto.getDescription());
        entity.setNumberOfPeople(dto.getNumberOfPeople());
        entity.setVictimCondition(dto.getVictimCondition());
        entity.setContactName(dto.getContactName());
        entity.setContactNumber(dto.getContactNumber());

        if (dto.getRecipientId() != null) {
            Recipient recipient = new Recipient();
            recipient.setId(dto.getRecipientId());
            entity.setRecipient(recipient);
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            entity.setRescueTeam(team);
        }

        if (dto.getDisasterEventId() != null) {
            DisasterEvent event = new DisasterEvent();
            event.setId(dto.getDisasterEventId());
            entity.setDisasterEvent(event);
        }

        if (dto.getGeoLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getGeoLocationId());
            entity.setLocation(location);
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = new DisasterZone();
            zone.setId(dto.getDisasterZoneId());
            entity.setDisasterZone(zone);
        }

        return entity;
    }


    // Entity >>>> ResponseDTO
    public VictimRequestResponseDTO toResponseDTO(VictimRequest entity) {

        VictimRequestResponseDTO dto = new VictimRequestResponseDTO();

        dto.setId(entity.getId());
        dto.setEmergencyType(entity.getEmergencyType());
        dto.setDescription(entity.getDescription());
        dto.setNumberOfPeople(entity.getNumberOfPeople());
        dto.setVictimCondition(entity.getVictimCondition());
        dto.setStatus(entity.getStatus());
        dto.setPriorityLevel(entity.getPriorityLevel());
        dto.setSeverityScore(entity.getSeverityScore());

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        if (entity.getRescueTeam() != null) {
            dto.setRescueTeamId(entity.getRescueTeam().getId());
        }

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getLocation() != null) {
            dto.setGeoLocationId(entity.getLocation().getId());
        }

        if (entity.getDisasterZone() != null) {
            dto.setDisasterZoneId(entity.getDisasterZone().getId());
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // Entity >>>> InternalDTO
    public VictimRequestInternalDTO toInternalDTO(VictimRequest entity) {

        VictimRequestInternalDTO dto = new VictimRequestInternalDTO();

        dto.setId(entity.getId());
        dto.setEmergencyType(entity.getEmergencyType());
        dto.setDescription(entity.getDescription());
        dto.setNumberOfPeople(entity.getNumberOfPeople());
        dto.setVictimCondition(entity.getVictimCondition());
        dto.setStatus(entity.getStatus());
        dto.setPriorityLevel(entity.getPriorityLevel());
        dto.setSeverityScore(entity.getSeverityScore());

        if (entity.getRecipient() != null) {
            dto.setRecipientId(entity.getRecipient().getId());
        }

        if (entity.getRescueTeam() != null) {
            dto.setRescueTeamId(entity.getRescueTeam().getId());
        }

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getLocation() != null) {
            dto.setGeoLocationId(entity.getLocation().getId());
        }

        if (entity.getDisasterZone() != null) {
            dto.setDisasterZoneId(entity.getDisasterZone().getId());
        }

        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    // UpdateDTO >>>> Entity
    public void updateEntity(VictimRequestUpdateDTO dto, VictimRequest entity) {

        if (dto.getEmergencyType() != null) {
            entity.setEmergencyType(dto.getEmergencyType());
        }

        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }

        if (dto.getNumberOfPeople() != null) {
            entity.setNumberOfPeople(dto.getNumberOfPeople());
        }

        if (dto.getVictimCondition() != null) {
            entity.setVictimCondition(dto.getVictimCondition());
        }

        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }

        if (dto.getPriorityLevel() != null) {
            entity.setPriorityLevel(dto.getPriorityLevel());
        }

        if (dto.getSeverityScore() != null) {
            entity.setSeverityScore(dto.getSeverityScore());
        }

        if (dto.getRescueTeamId() != null) {
            RescueTeam team = new RescueTeam();
            team.setId(dto.getRescueTeamId());
            entity.setRescueTeam(team);
        }

        if (dto.getGeoLocationId() != null) {
            GeoLocation location = new GeoLocation();
            location.setId(dto.getGeoLocationId());
            entity.setLocation(location);
        }

        if (dto.getDisasterZoneId() != null) {
            DisasterZone zone = new DisasterZone();
            zone.setId(dto.getDisasterZoneId());
            entity.setDisasterZone(zone);
        }
    }


    // Entity List >>>> ResponseDTO List
    public List<VictimRequestResponseDTO> toResponseDTOList(List<VictimRequest> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

}