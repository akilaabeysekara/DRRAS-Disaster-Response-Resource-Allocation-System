package lk.ijse.drras.service.disaster;

import lk.ijse.drras.dto.disaster.weatherdata.*;

import java.util.List;

public interface WeatherDataService {

    //Create new weather record
    WeatherDataResponseDTO createWeatherData(WeatherDataCreateDTO dto);

    //Update weather record
    WeatherDataResponseDTO updateWeatherData(WeatherDataUpdateDTO dto);

    //Get weather by id
    WeatherDataResponseDTO getWeatherDataById(String id);

    //Get all weather records
    List<WeatherDataResponseDTO> getAllWeatherData();

    //Delete weather record
    void deleteWeatherData(String id);

}