package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.DisasterReportType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class DisasterReport extends BaseEntity {

    @Id
    private String id;

    private String reportTitle;

    @Enumerated(EnumType.STRING)
    private DisasterReportType reportType; // SITREP, DAMAGE_REPORT

    @Column(columnDefinition = "TEXT")
    private String reportContent;

    private LocalDateTime reportDate;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @ManyToOne(fetch = FetchType.LAZY)
    private User createdBy;
}
