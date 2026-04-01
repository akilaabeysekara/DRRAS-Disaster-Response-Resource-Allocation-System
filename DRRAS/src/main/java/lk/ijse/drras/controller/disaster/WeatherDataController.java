package lk.ijse.drras.controller.disaster;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.weatherdata.*;
import lk.ijse.drras.service.disaster.WeatherDataService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/weather-data")
@RequiredArgsConstructor
public class WeatherDataController {

    private final WeatherDataService weatherDataService;

    //Create weather data
    @PostMapping
    public WeatherDataResponseDTO createWeatherData(
            @Valid @RequestBody WeatherDataCreateDTO dto
    ) {
        return weatherDataService.createWeatherData(dto);
    }

    //Update weather data
    @PutMapping
    public WeatherDataResponseDTO updateWeatherData(
            @Valid @RequestBody WeatherDataUpdateDTO dto
    ) {
        return weatherDataService.updateWeatherData(dto);
    }

    //Get weather data by id
    @GetMapping("/{id}")
    public WeatherDataResponseDTO getWeatherDataById(@PathVariable String id) {
        return weatherDataService.getWeatherDataById(id);
    }

    //Get all weather data
    @GetMapping
    public List<WeatherDataResponseDTO> getAllWeatherData() {
        return weatherDataService.getAllWeatherData();
    }

    //Delete weather data
    @DeleteMapping("/{id}")
    public void deleteWeatherData(@PathVariable String id) {
        weatherDataService.deleteWeatherData(id);
    }
}