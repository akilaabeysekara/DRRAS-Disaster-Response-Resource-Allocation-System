package lk.ijse.drras.service.impl;

import lk.ijse.drras.dto.WeatherDataDTO;
import lk.ijse.drras.entity.GeoLocation;
import lk.ijse.drras.entity.WeatherData;
import lk.ijse.drras.exception.ResourceNotFoundException;
import lk.ijse.drras.repository.GeoLocationRepository;
import lk.ijse.drras.repository.WeatherDataRepository;
import lk.ijse.drras.service.WeatherDataService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WeatherDataServiceImpl implements WeatherDataService {

    private final WeatherDataRepository weatherDataRepository;
    private final GeoLocationRepository geoLocationRepository;
    private final ModelMapper modelMapper;

    @Override
    public void saveWeatherData(WeatherDataDTO dto) {

        WeatherData weatherData = modelMapper.map(dto, WeatherData.class);

        //Generate ID
        String lastId = weatherDataRepository.findAll()
                .stream()
                .map(WeatherData::getId)
                .sorted()
                .reduce((first, second) -> second)
                .orElse(null);

        if (lastId == null) {
            weatherData.setId("WDT001");
        } else {
            int lastNumber = Integer.parseInt(lastId.substring(3));
            weatherData.setId(String.format("WDT%03d", lastNumber + 1));
        }

        GeoLocation geoLocation = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location Not Found"));

        weatherData.setLocation(geoLocation);

        weatherDataRepository.save(weatherData);
    }

    @Override
    public void updateWeatherData(String id, WeatherDataDTO dto) {

        WeatherData weatherData = weatherDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Weather Data Not Found"));

        weatherData.setTemperature(dto.getTemperature());
        weatherData.setRainfall(dto.getRainfall());
        weatherData.setWindSpeed(dto.getWindSpeed());
        weatherData.setHumidity(dto.getHumidity());
        weatherData.setRecordedAt(dto.getRecordedAt());

        GeoLocation geoLocation = geoLocationRepository.findById(dto.getLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location Not Found"));

        weatherData.setLocation(geoLocation);

        weatherDataRepository.save(weatherData);
    }

    @Override
    public void deleteWeatherData(String id) {

        weatherDataRepository.deleteById(id);
    }

    @Override
    public WeatherDataDTO getSelectedWeatherData(String id) {

        WeatherData weatherData = weatherDataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Weather Data Not Found"));

        WeatherDataDTO dto = modelMapper.map(weatherData, WeatherDataDTO.class);

        dto.setLocationId(weatherData.getLocation().getId());

        return dto;
    }

    @Override
    public List<WeatherDataDTO> getAllWeatherData() {

        return weatherDataRepository.findAll()
                .stream()
                .map(weatherData -> {

                    WeatherDataDTO dto = modelMapper.map(weatherData, WeatherDataDTO.class);

                    dto.setLocationId(weatherData.getLocation().getId());

                    return dto;
                })
                .toList();
    }
}