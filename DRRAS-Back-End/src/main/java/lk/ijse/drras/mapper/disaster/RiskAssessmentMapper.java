package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.riskassessment.RiskAssessmentInternalDTO;
import lk.ijse.drras.dto.disaster.riskassessment.RiskAssessmentCreateDTO;
import lk.ijse.drras.dto.disaster.riskassessment.RiskAssessmentUpdateDTO;
import lk.ijse.drras.dto.disaster.riskassessment.RiskAssessmentResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.RiskAssessment;
import lk.ijse.drras.entity.location.GeoLocation;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class RiskAssessmentMapper {

    // RequestDTO >>>> Entity
    public RiskAssessment toEntity(RiskAssessmentCreateDTO dto) {

        RiskAssessment riskAssessment = new RiskAssessment();

        DisasterEvent disasterEvent = new DisasterEvent();
        disasterEvent.setId(dto.getDisasterEventId());

        GeoLocation location = new GeoLocation();
        location.setId(dto.getLocationId());

        riskAssessment.setDisasterEvent(disasterEvent);
        riskAssessment.setLocation(location);
        riskAssessment.setRiskScore(dto.getRiskScore());
        riskAssessment.setRiskLevel(dto.getRiskLevel());
        riskAssessment.setAffectedPopulation(dto.getAffectedPopulation());
        riskAssessment.setVictimRequests(dto.getVictimRequests());
        riskAssessment.setAvailableResources(dto.getAvailableResources());
        riskAssessment.setAssessmentNotes(dto.getAssessmentNotes());

        return riskAssessment;
    }

    // Entity >>>> ResponseDTO
    public RiskAssessmentResponseDTO toResponseDTO(RiskAssessment entity) {

        RiskAssessmentResponseDTO dto = new RiskAssessmentResponseDTO();

        dto.setId(entity.getId());

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
        }

        dto.setRiskScore(entity.getRiskScore());
        dto.setRiskLevel(entity.getRiskLevel());
        dto.setAffectedPopulation(entity.getAffectedPopulation());
        dto.setVictimRequests(entity.getVictimRequests());
        dto.setAvailableResources(entity.getAvailableResources());
        dto.setAssessmentNotes(entity.getAssessmentNotes());

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            dto.setUpdatedAt(entity.getUpdatedAt().toString());
        }

        return dto;
    }

    // Entity >>>> Internal DTO
    public RiskAssessmentInternalDTO toDTO(RiskAssessment entity) {

        RiskAssessmentInternalDTO dto = new RiskAssessmentInternalDTO();

        dto.setId(entity.getId());

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getLocation() != null) {
            dto.setLocationId(entity.getLocation().getId());
        }

        dto.setRiskScore(entity.getRiskScore());
        dto.setRiskLevel(entity.getRiskLevel());
        dto.setAffectedPopulation(entity.getAffectedPopulation());
        dto.setVictimRequests(entity.getVictimRequests());
        dto.setAvailableResources(entity.getAvailableResources());
        dto.setAssessmentNotes(entity.getAssessmentNotes());

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(RiskAssessmentUpdateDTO dto, RiskAssessment entity) {

        if (dto.getRiskScore() != null) {
            entity.setRiskScore(dto.getRiskScore());
        }

        if (dto.getRiskLevel() != null) {
            entity.setRiskLevel(dto.getRiskLevel());
        }

        if (dto.getAffectedPopulation() != null) {
            entity.setAffectedPopulation(dto.getAffectedPopulation());
        }

        if (dto.getVictimRequests() != null) {
            entity.setVictimRequests(dto.getVictimRequests());
        }

        if (dto.getAvailableResources() != null) {
            entity.setAvailableResources(dto.getAvailableResources());
        }

        if (dto.getAssessmentNotes() != null) {
            entity.setAssessmentNotes(dto.getAssessmentNotes());
        }
    }

    // Entity List >>>> ResponseDTO List
    public List<RiskAssessmentResponseDTO> toResponseDTOList(List<RiskAssessment> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}