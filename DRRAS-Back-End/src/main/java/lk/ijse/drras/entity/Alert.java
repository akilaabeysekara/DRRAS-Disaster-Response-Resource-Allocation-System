package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.AlertSeverity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Alert extends BaseEntity {

    @Id
    private String id;

    private String title;
    private String message;

    @Enumerated(EnumType.STRING)
    private AlertSeverity severity;

    @ManyToOne(fetch = FetchType.LAZY)
    private DisasterEvent disasterEvent;

    @Column(nullable = false)
    private Boolean active;

    private LocalDateTime expiresAt;
}