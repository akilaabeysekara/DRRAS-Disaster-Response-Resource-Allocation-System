package lk.ijse.drras.dto.disaster;

import lk.ijse.drras.enums.disaster.DamageType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PublicDamageReportDTO {

    private String id;
    private DamageType damageType;
    private String disasterEventId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PublicDamageReportDTO from(DamageReportDTO report) {
        PublicDamageReportDTO dto = new PublicDamageReportDTO();
        dto.setId(report.getId());
        dto.setDamageType(report.getDamageType());
        dto.setDisasterEventId(report.getDisasterEventId());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUpdatedAt(report.getUpdatedAt());
        return dto;
    }
}
