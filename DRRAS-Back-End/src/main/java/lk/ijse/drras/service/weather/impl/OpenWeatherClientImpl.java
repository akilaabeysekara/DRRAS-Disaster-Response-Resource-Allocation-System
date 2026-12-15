package lk.ijse.drras.service.weather.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lk.ijse.drras.exception.CustomException;
import lk.ijse.drras.service.weather.OpenWeatherClient;
import lk.ijse.drras.service.weather.OpenWeatherReading;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
public class OpenWeatherClientImpl implements OpenWeatherClient {

    private static final Logger log = LoggerFactory.getLogger(OpenWeatherClientImpl.class);
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final ZoneId COLOMBO = ZoneId.of("Asia/Colombo");

    private final String apiKey;
    private final String apiUrl;
    private final RestClient client;

    public OpenWeatherClientImpl(
            @Value("${openweather.api.key:}") String apiKey,
            @Value("${openweather.api.url:https://api.openweathermap.org/data/2.5/weather}") String apiUrl) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.apiUrl = apiUrl;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(8));
        this.client = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public OpenWeatherReading current(double latitude, double longitude) {
        if (apiKey.isBlank()) {
            throw new CustomException("OpenWeather is not configured. Set OPENWEATHER_API_KEY.");
        }
        try {
            String body = client.get()
                    .uri(apiUrl + "?lat={lat}&lon={lon}&units=metric&appid={key}", latitude, longitude, apiKey)
                    .retrieve()
                    .body(String.class);
            return parse(body);
        } catch (RestClientResponseException exception) {
            log.warn("OpenWeather request failed with status {}", exception.getStatusCode().value());
            if (exception.getStatusCode().value() == 401) {
                throw new CustomException("OpenWeather rejected the API key.");
            }
            throw new CustomException("OpenWeather did not return weather for this location.");
        } catch (RestClientException exception) {
            log.warn("OpenWeather request failed");
            throw new CustomException("OpenWeather is not reachable.");
        }
    }

    static OpenWeatherReading parse(String body) {
        if (body == null || body.isBlank()) {
            throw new CustomException("OpenWeather response did not include a weather reading.");
        }
        try {
            JsonNode root = JSON.readTree(body);
            JsonNode main = root.path("main");
            if (!main.path("temp").isNumber()) {
                throw new CustomException("OpenWeather response did not include a weather reading.");
            }
            double rainfall = 0;
            JsonNode rain = root.path("rain");
            if (rain.path("1h").isNumber()) {
                rainfall = rain.path("1h").asDouble();
            } else if (rain.path("3h").isNumber()) {
                rainfall = rain.path("3h").asDouble();
            }
            double windMetresPerSecond = root.path("wind").path("speed").isNumber()
                    ? root.path("wind").path("speed").asDouble()
                    : 0;
            long observedAt = root.path("dt").asLong(0);
            LocalDateTime recordedAt = observedAt > 0
                    ? LocalDateTime.ofInstant(Instant.ofEpochSecond(observedAt), COLOMBO)
                    : LocalDateTime.now(COLOMBO);
            return new OpenWeatherReading(
                    round1(main.path("temp").asDouble()),
                    round1(Math.max(0, rainfall)),
                    round1(Math.max(0, windMetresPerSecond * 3.6)),
                    round1(Math.max(0, main.path("humidity").asDouble(0))),
                    recordedAt,
                    root.path("name").asText(""),
                    root.path("sys").path("country").asText("")
            );
        } catch (CustomException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new CustomException("OpenWeather response did not include a weather reading.");
        }
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
