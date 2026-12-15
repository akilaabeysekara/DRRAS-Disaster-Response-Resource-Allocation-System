package lk.ijse.drras.service.weather;

import lk.ijse.drras.dto.CityWeatherDTO;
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

    /**
     * Reads OpenWeather for the caller's coordinates and stores a weather observation.
     * A reading already stored within 8 km during the last 30 minutes is returned again.
     */
    WeatherDataDTO recordCurrentObservation(double latitude, double longitude);

    /**
     * Live OpenWeather readings for all 25 districts, ordered by province and district.
     * A complete snapshot is reused for ten minutes.
     */
    List<CityWeatherDTO> majorCityObservations();
}