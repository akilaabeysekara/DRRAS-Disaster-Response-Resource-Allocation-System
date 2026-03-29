package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.damagereport.DamageReportInternalDTO;
import lk.ijse.drras.dto.disaster.damagereport.DamageReportCreateDTO;
import lk.ijse.drras.dto.disaster.damagereport.DamageReportUpdateDTO;
import lk.ijse.drras.dto.disaster.damagereport.DamageReportResponseDTO;
import lk.ijse.drras.entity.disaster.DamageReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DamageReportMapper {

    // RequestDTO >>>> Entity
    public DamageReport toEntity(DamageReportCreateDTO dto) {

        if (dto == null) return null;

        DamageReport entity = new DamageReport();

        entity.setDamageType(dto.getDamageType());
        entity.setDescription(dto.getDescription());
        entity.setAffectedStructures(dto.getAffectedStructures());
        entity.setEstimatedCostLkr(dto.getEstimatedCostLkr());

        return entity;
    }

    // Entity >>>> ResponseDTO
    public DamageReportResponseDTO toResponseDTO(DamageReport entity) {

        if (entity == null) return null;

        DamageReportResponseDTO dto = new DamageReportResponseDTO();

        dto.setId(entity.getId());
        dto.setDamageType(entity.getDamageType());
        dto.setDescription(entity.getDescription());
        dto.setAffectedStructures(entity.getAffectedStructures());
        dto.setEstimatedCostLkr(entity.getEstimatedCostLkr());

        if (entity.getDisasterEvent() != null)
            dto.setDisasterEventId(entity.getDisasterEvent().getId());

        if (entity.getDisasterZone() != null)
            dto.setDisasterZoneId(entity.getDisasterZone().getId());

        if (entity.getLocation() != null)
            dto.setLocationId(entity.getLocation().getId());

        if (entity.getReportedBy() != null)
            dto.setReportedById(entity.getReportedBy().getId());

        if (entity.getOperationTask() != null)
            dto.setOperationTaskId(entity.getOperationTask().getId());

        if (entity.getCreatedAt() != null)
            dto.setCreatedAt(entity.getCreatedAt().toString());

        if (entity.getUpdatedAt() != null)
            dto.setUpdatedAt(entity.getUpdatedAt().toString());

        return dto;
    }

    // Entity >>>> Internal DTO
    public DamageReportInternalDTO toDTO(DamageReport entity) {

        if (entity == null) return null;

        DamageReportInternalDTO dto = new DamageReportInternalDTO();

        dto.setId(entity.getId());
        dto.setDamageType(entity.getDamageType());
        dto.setDescription(entity.getDescription());
        dto.setAffectedStructures(entity.getAffectedStructures());
        dto.setEstimatedCostLkr(entity.getEstimatedCostLkr());

        if (entity.getDisasterEvent() != null)
            dto.setDisasterEventId(entity.getDisasterEvent().getId());

        if (entity.getDisasterZone() != null)
            dto.setDisasterZoneId(entity.getDisasterZone().getId());

        if (entity.getLocation() != null)
            dto.setLocationId(entity.getLocation().getId());

        if (entity.getReportedBy() != null)
            dto.setReportedById(entity.getReportedBy().getId());

        if (entity.getOperationTask() != null)
            dto.setOperationTaskId(entity.getOperationTask().getId());

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(DamageReportUpdateDTO dto, DamageReport entity) {

        if (dto == null || entity == null) return;

        if (dto.getDamageType() != null)
            entity.setDamageType(dto.getDamageType());

        if (dto.getDescription() != null)
            entity.setDescription(dto.getDescription());

        if (dto.getAffectedStructures() != null)
            entity.setAffectedStructures(dto.getAffectedStructures());

        if (dto.getEstimatedCostLkr() != null)
            entity.setEstimatedCostLkr(dto.getEstimatedCostLkr());
    }

    // Entity List >>>> ResponseDTO List
    public List<DamageReportResponseDTO> toResponseDTOList(List<DamageReport> entities) {

        if (entities == null) return List.of();

        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Entity List >>>> Internal DTO List
    public List<DamageReportInternalDTO> toDTOList(List<DamageReport> entities) {

        if (entities == null) return List.of();

        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}