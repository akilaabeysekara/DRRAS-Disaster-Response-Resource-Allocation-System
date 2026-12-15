package lk.ijse.drras.entity;
import lk.ijse.drras.entity.geo.GeoLocation;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
public class WeatherData extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    private Double temperature;

    private Double rainfall;

    private Double windSpeed;

    private Double humidity;

    private LocalDateTime recordedAt;

    @ManyToOne
    private GeoLocation location;
}