package lk.ijse.drras.service;

import lk.ijse.drras.dto.WeatherDataDTO;

import java.util.List;
import java.util.UUID;
import lk.ijse.drras.util.PageResponse;
import org.springframework.data.domain.Pageable;

public interface WeatherDataService {

    void saveWeatherData(WeatherDataDTO dto);

    void updateWeatherData(UUID id, WeatherDataDTO dto);

    void deleteWeatherData(UUID id);

    WeatherDataDTO getSelectedWeatherData(UUID id);

    List<WeatherDataDTO> getAllWeatherData();

    PageResponse<WeatherDataDTO> pageWeatherData(Pageable pageable);
}