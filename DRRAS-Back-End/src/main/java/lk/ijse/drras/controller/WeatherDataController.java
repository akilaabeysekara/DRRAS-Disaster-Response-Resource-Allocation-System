package lk.ijse.drras.controller;

import jakarta.validation.Valid;
import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.service.WeatherDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/weather-data")
@RequiredArgsConstructor
public class WeatherDataController {

    private final WeatherDataService weatherDataService;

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

    @GetMapping("/{id}")
    public ResponseEntity<?> getSelectedWeatherData(
            @PathVariable UUID id
    ) {

        return ResponseEntity.ok(
                weatherDataService.getSelectedWeatherData(id)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllWeatherData() {

        return ResponseEntity.ok(
                weatherDataService.getAllWeatherData()
        );
    }
}