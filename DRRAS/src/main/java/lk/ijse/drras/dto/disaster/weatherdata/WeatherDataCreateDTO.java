package lk.ijse.drras.dto.disaster.weatherdata;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WeatherDataCreateDTO {

    @NotBlank(message = "WeatherData ID is required")
    private String id;

    @NotBlank(message = "DisasterEvent ID is required")
    private String disasterEventId;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    // Temperature in Celsius (-80 to 60 realistic earth range)
    @DecimalMin(value = "-80.0", message = "Temperature cannot be lower than -80°C")
    @DecimalMax(value = "60.0", message = "Temperature cannot exceed 60°C")
    private Double temperature;

    // Rainfall (mm)
    @DecimalMin(value = "0.0", message = "Rainfall cannot be negative")
    private Double rainfall;

    // Wind speed (km/h)
    @DecimalMin(value = "0.0", message = "Wind speed cannot be negative")
    private Double windSpeed;

    // Humidity %
    @DecimalMin(value = "0.0", message = "Humidity cannot be below 0%")
    @DecimalMax(value = "100.0", message = "Humidity cannot exceed 100%")
    private Double humidity;

    // Pressure (hPa)
    @DecimalMin(value = "800.0", message = "Pressure too low")
    @DecimalMax(value = "1200.0", message = "Pressure too high")
    private Double pressure;

    @NotNull(message = "Recorded time is required")
    private LocalDateTime recordedAt;
}