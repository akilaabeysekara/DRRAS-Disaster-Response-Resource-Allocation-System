package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.CityWeatherDTO;
import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.service.weather.WeatherDataService;
import lk.ijse.drras.util.APIResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/weather-data")
@RequiredArgsConstructor
public class WeatherDataController {

    private final WeatherDataService weatherDataService;

    @PostMapping("/current")
    public ResponseEntity<APIResponse<WeatherDataDTO>> recordCurrentObservation(
            @RequestParam double latitude,
            @RequestParam double longitude
    ) {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Weather observation recorded",
                weatherDataService.recordCurrentObservation(latitude, longitude)
        ));
    }

    @PostMapping
    public ResponseEntity<?> saveWeatherData(
            @Valid @RequestBody WeatherDataDTO dto
    ) {

        weatherDataService.saveWeatherData(dto);

        return new ResponseEntity<>(
                "Weather Data Saved Successfully",
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWeatherData(
            @PathVariable UUID id,
            @Valid @RequestBody WeatherDataDTO dto
    ) {

        weatherDataService.updateWeatherData(id, dto);

        return ResponseEntity.ok(
                "Weather Data Updated Successfully"
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWeatherData(
            @PathVariable UUID id
    ) {

        weatherDataService.deleteWeatherData(id);

        return ResponseEntity.ok(
                "Weather Data Deleted Successfully"
        );
    }

    @GetMapping("/cities")
    public ResponseEntity<APIResponse<List<CityWeatherDTO>>> majorCityObservations() {
        return ResponseEntity.ok(new APIResponse<>(
                HttpStatus.OK.value(),
                "Live weather for all 25 districts",
                weatherDataService.majorCityObservations()
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedWeatherData(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                weatherDataService.getSelectedWeatherData(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllWeatherData(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort) {
        if (!lk.ijse.drras.util.PageRequests.requested(page, size)) {
            return ResponseEntity.ok(weatherDataService.getAllWeatherData());
        }
        return ResponseEntity.ok(weatherDataService.pageWeatherData(
                lk.ijse.drras.util.PageRequests.of(page, size, sort, lk.ijse.drras.util.SortFields.WEATHER, lk.ijse.drras.util.SortFields.ID)));
    }
}