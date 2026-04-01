package lk.ijse.drras.entity.disaster;

import jakarta.persistence.*;
import lk.ijse.drras.entity.base.BaseEntity;
import lk.ijse.drras.entity.location.GeoLocation;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(indexes = {
        @Index(name="idx_weather_disaster", columnList="disasterEvent_id"),
        @Index(name="idx_weather_location", columnList="location_id")
})
public class WeatherData extends BaseEntity {

    @Id
    private String id;

    // Disaster this weather data belongs to
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private DisasterEvent disasterEvent;

    // Location where weather is recorded
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private GeoLocation location;

    // Temperature in Celsius
    private Double temperature;

    // Rainfall amount (mm)
    private Double rainfall;

    // Wind speed (km/h)
    private Double windSpeed;

    // Humidity percentage
    private Double humidity;

    // Atmospheric pressure (hPa)
    private Double pressure;

    // When the weather observation was recorded
    private LocalDateTime recordedAt;
}