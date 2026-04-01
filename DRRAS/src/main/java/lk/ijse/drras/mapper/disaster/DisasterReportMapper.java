package lk.ijse.drras.mapper.disaster;

import lk.ijse.drras.dto.disaster.disasterreport.DisasterReportCreateDTO;
import lk.ijse.drras.dto.disaster.disasterreport.DisasterReportUpdateDTO;
import lk.ijse.drras.dto.disaster.disasterreport.DisasterReportResponseDTO;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.DisasterReport;
import lk.ijse.drras.entity.user.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DisasterReportMapper {

    // RequestDTO >>>> Entity
    public DisasterReport toEntity(DisasterReportCreateDTO dto) {

        DisasterReport report = new DisasterReport();

        report.setReportTitle(dto.getReportTitle());
        report.setReportType(dto.getReportType());
        report.setReportContent(dto.getReportContent());
        report.setReportDate(dto.getReportDate());

        DisasterEvent disasterEvent = new DisasterEvent();
        disasterEvent.setId(dto.getDisasterEventId());
        report.setDisasterEvent(disasterEvent);

        User user = new User();
        user.setId(dto.getCreatedByUserId());
        report.setCreatedBy(user);

        return report;
    }

    // Entity >>>> ResponseDTO
    public DisasterReportResponseDTO toResponseDTO(DisasterReport entity) {

        DisasterReportResponseDTO dto = new DisasterReportResponseDTO();

        dto.setId(entity.getId());
        dto.setReportTitle(entity.getReportTitle());
        dto.setReportType(entity.getReportType());
        dto.setReportContent(entity.getReportContent());
        dto.setReportDate(entity.getReportDate());

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getCreatedBy() != null) {
            dto.setCreatedByUserId(entity.getCreatedBy().getId());
        }

        return dto;
    }

    // Entity >>>> DTO
    public lk.ijse.drras.dto.disaster.disasterreport.DisasterReportInternalDTO toDTO(DisasterReport entity) {

        lk.ijse.drras.dto.disaster.disasterreport.DisasterReportInternalDTO dto = new lk.ijse.drras.dto.disaster.disasterreport.DisasterReportInternalDTO();

        dto.setId(entity.getId());
        dto.setReportTitle(entity.getReportTitle());
        dto.setReportType(entity.getReportType());
        dto.setReportContent(entity.getReportContent());
        dto.setReportDate(entity.getReportDate());

        if (entity.getDisasterEvent() != null) {
            dto.setDisasterEventId(entity.getDisasterEvent().getId());
        }

        if (entity.getCreatedBy() != null) {
            dto.setCreatedByUserId(entity.getCreatedBy().getId());
        }

        return dto;
    }

    // UpdateDTO >>>> Entity
    public void updateEntity(DisasterReportUpdateDTO dto, DisasterReport entity) {

        entity.setReportTitle(dto.getReportTitle());
        entity.setReportType(dto.getReportType());
        entity.setReportContent(dto.getReportContent());
        entity.setReportDate(dto.getReportDate());
    }

    // Entity List >>>> ResponseDTO List
    public List<DisasterReportResponseDTO> toResponseDTOList(List<DisasterReport> entities) {
        return entities.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
}