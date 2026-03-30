package lk.ijse.drras.service.disaster.impl;

import lombok.RequiredArgsConstructor;
import lk.ijse.drras.dto.disaster.weatherdata.*;
import lk.ijse.drras.entity.disaster.DisasterEvent;
import lk.ijse.drras.entity.disaster.WeatherData;
import lk.ijse.drras.entity.location.GeoLocation;
import lk.ijse.drras.mapper.disaster.WeatherDataMapper;
import lk.ijse.drras.repository.disaster.WeatherDataRepository;
import lk.ijse.drras.repository.disaster.DisasterEventRepository;
import lk.ijse.drras.repository.location.GeoLocationRepository;
import lk.ijse.drras.service.disaster.WeatherDataService;
import lk.ijse.drras.util.IdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeatherDataServiceImpl implements WeatherDataService {

    private final WeatherDataRepository weatherDataRepository;
    private final DisasterEventRepository disasterEventRepository;
    private final GeoLocationRepository geoLocationRepository;

    private final WeatherDataMapper weatherDataMapper;
    private final IdGenerator idGenerator;

    //Create weather data
    @Override
    public WeatherDataResponseDTO createWeatherData(WeatherDataCreateDTO dto) {

        //Generate ID
        String id = idGenerator.generate("weather_data", "WDA");

        //Find disaster event
        DisasterEvent disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                .orElseThrow(() -> new RuntimeException("DisasterEvent not found"));

        //Find location
        GeoLocation location = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));

        //Map DTO to entity
        WeatherData entity = weatherDataMapper.toEntity(dto, disasterEvent, location);

        entity.setId(id);

        //Save entity
        WeatherData saved = weatherDataRepository.save(entity);

        //Return response DTO
        return weatherDataMapper.toResponseDTO(saved);
    }

    //Update weather data
    @Override
    public WeatherDataResponseDTO updateWeatherData(WeatherDataUpdateDTO dto) {

        WeatherData entity = weatherDataRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("WeatherData not found"));

        DisasterEvent disasterEvent = null;
        GeoLocation location = null;

        //Update disaster if provided
        if (dto.getDisasterEventId() != null) {
            disasterEvent = disasterEventRepository.findById(dto.getDisasterEventId())
                    .orElseThrow(() -> new RuntimeException("DisasterEvent not found"));
        }

        //Update location if provided
        if (dto.getLocationId() != null) {
            location = geoLocationRepository.findById(dto.getLocationId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
        }

        //Update entity fields
        weatherDataMapper.updateEntity(dto, entity, disasterEvent, location);

        WeatherData updated = weatherDataRepository.save(entity);

        return weatherDataMapper.toResponseDTO(updated);
    }

    //Get weather data by id
    @Override
    public WeatherDataResponseDTO getWeatherDataById(String id) {

        WeatherData entity = weatherDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("WeatherData not found"));

        return weatherDataMapper.toResponseDTO(entity);
    }

    //Get all weather data
    @Override
    public List<WeatherDataResponseDTO> getAllWeatherData() {

        List<WeatherData> list = weatherDataRepository.findAll();

        return weatherDataMapper.toResponseDTOList(list);
    }

    //Delete weather data
    @Override
    public void deleteWeatherData(String id) {

        WeatherData entity = weatherDataRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("WeatherData not found"));

        weatherDataRepository.delete(entity);
    }
}