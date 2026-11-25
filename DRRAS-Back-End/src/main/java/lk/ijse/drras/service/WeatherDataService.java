package lk.ijse.drras.service;

import lk.ijse.drras.dto.WeatherDataDTO;

import java.util.List;
import java.util.UUID;

public interface WeatherDataService {

    void saveWeatherData(WeatherDataDTO dto);

    void updateWeatherData(UUID id, WeatherDataDTO dto);

    void deleteWeatherData(UUID id);

    WeatherDataDTO getSelectedWeatherData(UUID id);

    List<WeatherDataDTO> getAllWeatherData();
}