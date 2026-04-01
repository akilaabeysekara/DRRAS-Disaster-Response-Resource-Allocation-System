package lk.ijse.drras.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class WeatherData extends BaseEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String id;

    private Double temperature;

    private Double rainfall;

    private Double windSpeed;

    private Double humidity;

    private LocalDateTime recordedAt;

    @ManyToOne
    private GeoLocation location;
}