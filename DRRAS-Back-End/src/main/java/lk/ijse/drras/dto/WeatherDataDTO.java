package lk.ijse.drras.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WeatherDataDTO {

    private String id;

    @NotNull(message = "Temperature is required")
    private Double temperature;

    @NotNull(message = "Rainfall is required")
    private Double rainfall;

    @NotNull(message = "Wind speed is required")
    private Double windSpeed;

    @NotNull(message = "Humidity is required")
    private Double humidity;

    @NotNull(message = "Recorded date and time is required")
    private LocalDateTime recordedAt;

    @NotBlank(message = "Location ID is required")
    private String locationId;

    /** Place labels copied from the stored location. Omitted on a manual save. */
    private String address;
    private String district;
    private String province;
}