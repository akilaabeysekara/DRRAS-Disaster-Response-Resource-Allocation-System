package lk.ijse.drras.service;

import lk.ijse.drras.dto.WeatherDataDTO;

import java.util.List;

public interface WeatherDataService {

    void saveWeatherData(WeatherDataDTO dto);

    void updateWeatherData(String id, WeatherDataDTO dto);

    void deleteWeatherData(String id);

    WeatherDataDTO getSelectedWeatherData(String id);

    List<WeatherDataDTO> getAllWeatherData();
}