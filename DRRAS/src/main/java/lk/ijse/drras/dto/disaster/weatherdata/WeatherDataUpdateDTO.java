package lk.ijse.drras.dto.disaster.weatherdata;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WeatherDataUpdateDTO {

    @NotBlank(message = "WeatherData ID is required")
    private String id;

    private String disasterEventId;

    private String locationId;

    @DecimalMin(value = "-80.0", message = "Temperature cannot be lower than -80°C")
    @DecimalMax(value = "60.0", message = "Temperature cannot exceed 60°C")
    private Double temperature;

    @DecimalMin(value = "0.0", message = "Rainfall cannot be negative")
    private Double rainfall;

    @DecimalMin(value = "0.0", message = "Wind speed cannot be negative")
    private Double windSpeed;

    @DecimalMin(value = "0.0", message = "Humidity cannot be below 0%")
    @DecimalMax(value = "100.0", message = "Humidity cannot exceed 100%")
    private Double humidity;

    @DecimalMin(value = "800.0", message = "Pressure too low")
    @DecimalMax(value = "1200.0", message = "Pressure too high")
    private Double pressure;

    private LocalDateTime recordedAt;
}