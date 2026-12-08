package lk.ijse.drras.service.weather;

import java.time.LocalDateTime;

public record OpenWeatherReading(
        double temperature,
        double rainfall,
        double windSpeed,
        double humidity,
        LocalDateTime recordedAt,
        String placeName,
        String country
) {
}
