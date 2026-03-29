package lk.ijse.drras.dto.disaster.weatherdata;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WeatherDataResponseDTO {

    private String id;

    private String disasterEventId;

    private String locationId;

    private Double temperature;

    private Double rainfall;

    private Double windSpeed;

    private Double humidity;

    private Double pressure;

    private LocalDateTime recordedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}