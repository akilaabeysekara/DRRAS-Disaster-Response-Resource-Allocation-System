package lk.ijse.drras.dto.geo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class WeatherMapMarkerDTO {

    private UUID id;
    private Double temperature;
    private Double rainfall;
    private Double windSpeed;
    private Double humidity;
    private LocalDateTime recordedAt;
    private Double latitude;
    private Double longitude;
}
