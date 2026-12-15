package lk.ijse.drras.service.weather.impl;

import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.weather.OpenWeatherReading;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenWeatherClientTest {

    @Test
    void parsesMetricReadingIntoObservationFields() {
        long epoch = Instant.parse("2026-11-28T07:30:00Z").getEpochSecond();
        String body = """
                {
                  "main": {"temp": 28.41, "humidity": 88},
                  "wind": {"speed": 15},
                  "rain": {"1h": 38.64},
                  "dt": %d,
                  "name": "Colombo",
                  "sys": {"country": "LK"}
                }
                """.formatted(epoch);

        OpenWeatherReading reading = OpenWeatherClientImpl.parse(body);

        assertThat(reading.temperature()).isEqualTo(28.4);
        assertThat(reading.rainfall()).isEqualTo(38.6);
        assertThat(reading.windSpeed()).isEqualTo(54.0);
        assertThat(reading.humidity()).isEqualTo(88.0);
        assertThat(reading.recordedAt()).isEqualTo(LocalDateTime.of(2026, 11, 28, 13, 0));
        assertThat(reading.placeName()).isEqualTo("Colombo");
        assertThat(reading.country()).isEqualTo("LK");
    }

    @Test
    void missingRainIsZero() {
        OpenWeatherReading reading = OpenWeatherClientImpl.parse("""
                {"main": {"temp": 27, "humidity": 70}, "wind": {"speed": 2}, "name": "Galle"}
                """);

        assertThat(reading.rainfall()).isZero();
        assertThat(reading.windSpeed()).isEqualTo(7.2);
    }

    @Test
    void rejectsABodyWithoutTemperature() {
        assertThatThrownBy(() -> OpenWeatherClientImpl.parse("{\"cod\":401}"))
                .isInstanceOf(CustomException.class)
                .hasMessage("OpenWeather response did not include a weather reading.");
    }
}
