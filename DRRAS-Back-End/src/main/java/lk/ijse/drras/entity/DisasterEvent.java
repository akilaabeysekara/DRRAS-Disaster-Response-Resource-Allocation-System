package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class DisasterEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String disasterType;
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    private GeoLocation location;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
