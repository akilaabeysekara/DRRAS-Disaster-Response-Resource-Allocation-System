package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lk.ijse.drras.enums.AuditAction;
import lk.ijse.drras.enums.AuditEntityType;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AuditLog extends BaseEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private AuditEntityType entityType; // e.g. VictimRequest

    private String entityId;   // VR00012

    @Enumerated(EnumType.STRING)
    private AuditAction action;    // CREATE, UPDATE, DELETE, ALLOCATE

    private String oldValue;
    private String newValue;

    private String ipAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    private User performedBy;

    @Column(columnDefinition = "TEXT")
    private String details;
}
